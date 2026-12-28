package com.OrderYourFood.OrderService.service;

import com.OrderYourFood.OrderService.dto.*;
import com.OrderYourFood.OrderService.entity.*;
import com.OrderYourFood.OrderService.exception.InvalidArgumentException;
import com.OrderYourFood.OrderService.exception.ResourceNotFoundException;
import com.OrderYourFood.OrderService.kafka.DeliverySearchEventPublisher;
import com.OrderYourFood.OrderService.repository.*;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeoutException;

@Service
public class OrderService {
    private final OrderRepository orderRepository;
    private final OrderItemRepository itemRepository;
    private final OrderStageRepository stageRepository;
    private final PaymentConnection paymentConnection;
    private final RestaurantConnection restaurantConnection;
    private final DeliverySearchEventPublisher deliverySearchPublisher;
    private final NotificationPublisher notificationPublisher;
    private final DeliveryConnection deliveryConnection;
    private final OrderAddonsRepository orderAddonsRepository;
    private final NotificationConnection notificationConnection;

    public OrderService(OrderRepository orderRepository, OrderItemRepository itemRepository, OrderStageRepository stageRepository, PaymentConnection paymentConnection, RestaurantConnection restaurantConnection, DeliverySearchEventPublisher deliverySearchPublisher, NotificationPublisher notificationPublisher, DeliveryConnection deliveryConnection, OrderAddonsRepository orderAddonsRepository, NotificationConnection notificationConnection) {
        this.orderRepository = orderRepository;
        this.itemRepository = itemRepository;
        this.stageRepository = stageRepository;
        this.paymentConnection = paymentConnection;
        this.restaurantConnection = restaurantConnection;
        this.deliverySearchPublisher = deliverySearchPublisher;
        this.notificationPublisher = notificationPublisher;
        this.deliveryConnection = deliveryConnection;
        this.orderAddonsRepository = orderAddonsRepository;
        this.notificationConnection = notificationConnection;
    }

    public List<OrderWrapper> getMyActiveOrders(UUID id){
        List<OrderStatus> excludedStatus = List.of(
                OrderStatus.DELIVERED,OrderStatus.CANCELLED, OrderStatus.RESTAURANT_REJECTED,
                OrderStatus.PAYMENT_FAILED, OrderStatus.PAYMENT_TIMEOUT,
                OrderStatus.PAYMENT_REFUNDED
        );
        List<Order> orders = orderRepository.findAllActiveByUserId(id, excludedStatus);
        return orders.stream()
                .map((order)->(OrderWrapper.from(order,true)))
                .toList();
    }

    public List<OrderWrapper> getOrderHistory(UUID id) {
        List<Order> orders = orderRepository.findAllByUserId(id);
        return orders.stream()
                .map((order)->(OrderWrapper.from(order,true)))
                .toList();
    }

    public OrderWrapper getOrderInfo(UUID userId, UUID orderId) {
        Order order = orderRepository.findAllByIdAndUserId(orderId, userId)
                .orElseThrow(
                        ()->(new ResourceNotFoundException("No such order found"))
                );
        return OrderWrapper.from(order, true);
    }

    public List<OrderWrapper> getAllRestaurantOrder(UUID userId, UUID restaurantId) {
        boolean isAdmin = restaurantConnection.isRestaurantAdmin(restaurantId);
        if(!isAdmin)
            throw new InvalidArgumentException("Action denied, not owner of restaurant");
        List<Order> orders = orderRepository.findAllByRestaurantId(restaurantId);
        return orders.stream()
                .map((order)->(OrderWrapper.from(order,false)))
                .toList();
    }

    @Transactional
    public void updateOrderStage(Order order,OrderStage newStage){
        stageRepository.findCurrentStageOfOrder(order)
                .ifPresent(oldStage -> oldStage.setActive(false));
        order.updateOrderStage(newStage);
    }

    @Transactional
    public OrderWrapper placeOrder(UUID userId, UUID idempotenceKey, CartResponse cart){
        Order repeatOrder = orderRepository.findByIdempotenceKey(idempotenceKey)
                .orElse(null);
        if(repeatOrder!=null)
            return OrderWrapper.from(repeatOrder, true);
        //
        List<OrderItem> orderItemList = new ArrayList<>();
        cart.cartItemInfoResponseList()
            .forEach((item)->{
                List<OrderAddons> addons = item.addonsList().stream()
                        .map(OrderAddons::new).toList();
                OrderItem orderItem = new OrderItem(item);
                orderItem.setAddonsList(addons);
                orderAddonsRepository.saveAll(addons);
                itemRepository.save(orderItem);
                orderItemList.add(orderItem);
            });
        OrderStage stage = new OrderStage(
                OrderStatus.PROCESSING,
                true,
                "Order placed"
        );
        double number_of_items = cart.cartItemInfoResponseList().stream()
                .map(CartItemInfoResponse::groupQuantity)
                .reduce(Double::sum)
                .orElse(-1.0);
        Order order = new Order(
                null, cart.cartItemInfoResponseList().getFirst().restaurantId(), userId,
                null,cart.cartPrice(),number_of_items, orderItemList , idempotenceKey,
                cart.deliveryInfo()
                );
        updateOrderStage(order, stage);
        orderRepository.save(order);
        stageRepository.save(stage);
        OrderWrapper orderWrapper = OrderWrapper.from(order, stage, true);
        notificationPublisher.createAndSendNotification(orderWrapper);
        return orderWrapper;
    }

    @Transactional
    public void paymentSuccess(PaymentWrapper payment){
        List<Order> orders = orderRepository.lockAllByIdIn(payment.orderIds());
        List<OrderStage> orderStageList = stageRepository.findCurrentStageOfAllOrders(orders);

        if(orders.size() < orderStageList.size())
            throw new RuntimeException("multiple active stages of order found");
        else if(orders.size() > orderStageList.size())
            throw new RuntimeException("no active stage of certain orders found");

        List<Order> ordersToRefund =  orderStageList.stream()
                .filter((os)->(
                        os.getStatus()!=OrderStatus.PROCESSING &&
                                os.getStatus()!=OrderStatus.PAYMENT_COMPLETED &&
                                os.getStatus()!=OrderStatus.PAYMENT_REFUNDED
                        ))
                .map(OrderStage::getOrder)
                .toList();

        if(!ordersToRefund.isEmpty()){
            UUID userId = ordersToRefund.getFirst().getUserId();
            paymentConnection.initiateRefund(
                    new RefundRequest(userId,
                            ordersToRefund.stream().map(Order::getId).toList(),
                            UUID.randomUUID(),
                            ordersToRefund.stream().map(Order::getAmount).reduce(Double::sum).orElse(0.0)
                            )
            );
            ordersToRefund.forEach((order)->{
                List<CartItemInfoRequest> req = order.getOrderItemList().stream()
                        .map(CartItemInfoRequest::from)
                        .toList();
                restaurantConnection.orderCancel(req);
            });
        }
        ordersToRefund
                .forEach((os)->
                        {
                            OrderStage refundStage = new OrderStage(
                                    OrderStatus.PAYMENT_REFUNDED, true, "Payment Complete after time out"
                            );
                            updateOrderStage(os, refundStage);
                            stageRepository.save(refundStage);
                            orderRepository.save(os);
                        }
        );
        //
        List<Order> newOrders = orderStageList.stream()
                .filter((os)->
                        os.getStatus()==OrderStatus.PROCESSING
                        )
                .map((os)-> {
                        Order od = os.getOrder();
                        OrderStage nextStage = new OrderStage(
                                OrderStatus.PAYMENT_COMPLETED, true, "payment Completed with trxn Id : " + payment.paymentId().toString()
                        );
                        updateOrderStage(od, nextStage);
                        stageRepository.save(nextStage);
                        orderRepository.save(od);
                        return od;
                        }
                )
                .toList();
        //
        orders.forEach((o)->
                    o.setPaymentId(payment.paymentId())
                    );
        //
         // offer new orders to restaurant RestaurantOrderMQ
        // restaurant connection . send Order
        List<RestaurantOrderWrapper> placedOrders = newOrders.stream()
                .map((order)->{
                    return restaurantConnection.createRestaurantOrder(
                            UUID.randomUUID(),
                            OrderWrapper.from(order, false)
                    ).getBody();
                }
                )
                .toList();

        //
        orders
            .forEach(
                    (order)->{
                        notificationPublisher.createAndSendNotification(
                                OrderWrapper.from(order, false)
                        );
                    });
    }

    @Transactional
    public void paymentFailed(PaymentWrapper payment){
        List<Order> orders = orderRepository.lockAllByIdIn(payment.orderIds());
        List<OrderStage> orderStageList = stageRepository.findCurrentStageOfAllOrders(orders);

        if(orders.size() < orderStageList.size())
            throw new RuntimeException("multiple active stages of order found");
        else if(orders.size() > orderStageList.size())
            throw new RuntimeException("no active stage of certain orders found");

        //
        orderStageList.stream()
                .filter((os)->(os.getStatus()==OrderStatus.PROCESSING))
                .forEach(
                        (os)->{
                            OrderStage failedStage =  new OrderStage(
                                    OrderStatus.PAYMENT_FAILED, true, "Payment failed ."
                            );
                            updateOrderStage(os.getOrder(),failedStage);
                            stageRepository.save(failedStage);
                            orderRepository.save(os.getOrder());
                        }
                );
        orders.forEach((order)->{
            List<CartItemInfoRequest> req = order.getOrderItemList().stream()
                    .map(CartItemInfoRequest::from)
                    .toList();
            restaurantConnection.orderCancel(req);
        });
        orders
                .forEach(
                        (order)->{
                            notificationPublisher.createAndSendNotification(
                                    OrderWrapper.from(order, false)
                            );
                        });
    }

    @Transactional
    public void paymentTimeOut(PaymentWrapper payment){
        List<Order> orders = orderRepository.lockAllByIdIn(payment.orderIds());
        List<OrderStage> orderStageList = stageRepository.findCurrentStageOfAllOrders(orders);

        if(orders.size() < orderStageList.size())
            throw new RuntimeException("multiple active stages of order found");
        else if(orders.size() > orderStageList.size())
            throw new RuntimeException("no active stage of certain orders found");

        //
        orderStageList.stream()
                .filter((os)->(os.getStatus()==OrderStatus.PROCESSING))
                .forEach(
                        (os)->{
                            OrderStage timeoutStage = new OrderStage(
                                    OrderStatus.PAYMENT_TIMEOUT, true, "Payment timed out , could not be processed."
                            );
                            updateOrderStage(os.getOrder(), timeoutStage);
                            stageRepository.save(timeoutStage);
                            orderRepository.save(os.getOrder());
                        }
                );
        orders.forEach((order)->{
            List<CartItemInfoRequest> req = order.getOrderItemList().stream()
                    .map(CartItemInfoRequest::from)
                    .toList();
            restaurantConnection.orderCancel(req);
        });
        orders
                .forEach(
                        (order)->{
                            notificationPublisher.createAndSendNotification(
                                    OrderWrapper.from(order, false)
                            );
                        });
    }

    @Transactional
    public OrderWrapper cancelOrder(UUID userId, UUID orderId) {
        Order order = orderRepository.lockById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

        if (!Objects.equals(order.getUserId(), userId)) {
            throw new InvalidArgumentException("Action unauthorized");
        }

        OrderStage stage = stageRepository.findCurrentStageOfOrder(order)
                .orElseThrow(() -> new RuntimeException("No current stage for order"));

        if (stage.getStatus() == OrderStatus.CANCELLED) {
            return OrderWrapper.from(order, false);
        }

        if (stage.getStatus() == OrderStatus.PROCESSING) {
            restaurantConnection.orderCancel(
                    order.getOrderItemList().stream().map(CartItemInfoRequest::from).toList()
            );
        } else if (stage.getStatus() == OrderStatus.PAYMENT_COMPLETED || stage.getStatus() == OrderStatus.PREPAIRING) {
            deliveryConnection.cancelDeliveryForOrder(orderId);

            restaurantConnection.orderCancel(
                    order.getOrderItemList().stream().map(CartItemInfoRequest::from).toList()
            );

            paymentConnection.initiateRefund(new RefundRequest(
                    order.getUserId(), List.of(orderId), UUID.randomUUID(), order.getAmount()
            ));
        } else {
            throw new InvalidArgumentException("Not allowed to cancel order at stage: " + stage.getStatus());
        }

        OrderStage newStage = new OrderStage(
                OrderStatus.CANCELLED, true, "User cancelled the order"
        );
        updateOrderStage(order, newStage);
        stageRepository.save(newStage);
        orderRepository.save(order);

        OrderWrapper orderWrapper = OrderWrapper.from(order, false);
        notificationPublisher.createAndSendNotification(orderWrapper);
        return orderWrapper;
    }

    @Transactional
    public OrderWrapper restaurantAccepted(UUID orderId, long durationMinutes) throws ExecutionException, InterruptedException, TimeoutException {
        Order order = orderRepository.lockById(orderId)
                .orElseThrow(
                        ()->(new ResourceNotFoundException("Order not Found"))
                );
        OrderStage stage = stageRepository.findCurrentStageOfOrder(order)
                .orElseThrow(
                        ()->(new RuntimeException("No active stage of order found"))
                );
        if(stage.getStatus()==OrderStatus.PREPAIRING)
            return OrderWrapper.from(order, false);
        if(stage.getStatus()!=OrderStatus.PAYMENT_COMPLETED)
            throw new InvalidArgumentException("Can only accept order after payment completed");
        OrderStage newStage = new OrderStage(
                OrderStatus.PREPAIRING, true, "Restaurant Accepted"
        );
        order.setPrepCompleteTime(Instant.now().plus(durationMinutes, ChronoUnit.MINUTES));
        updateOrderStage(order, newStage);
        stageRepository.save(newStage);
        orderRepository.save(order);
        //
        // searchDeliveryPartner trigger( the function will be implemented later in a deliveryConnection
        deliverySearchPublisher.publish(
                new DeliverySearchRequest(
                        orderId,
                        order.getUserId(),
                        order.getRestaurantId(),
                        "No Name just UUID for now",
                        order.getRestaurantAddressString(),
                        order.getRestaurantLatitude(),
                        order.getRestaurantLongitude(),
                        order.getCustomerAddressString(),
                        order.getCustomerLatitude(),
                        order.getCustomerLongitude(),
                        order.getDeliveryCharge(),
                        order.getDeliveryDuration().getSeconds(),
                        Instant.now()
                        )
        );
        OrderWrapper orderWrapper = OrderWrapper.from(order, false);
        notificationPublisher.createAndSendNotification(orderWrapper);
        return orderWrapper;
    }

    @Transactional
    public OrderWrapper restaurantRejected(UUID orderId, String msg){
        Order order = orderRepository.lockById(orderId)
                .orElseThrow(
                        ()->(new ResourceNotFoundException("Order not found"))
                );
        OrderStage stage = stageRepository.findCurrentStageOfOrder(order)
                .orElseThrow(
                        ()->(new RuntimeException("No current stage for order"))
                );
        //
        if(stage.getStatus()==OrderStatus.RESTAURANT_REJECTED)
            return OrderWrapper.from(order, false);
        if(stage.getStatus()!=OrderStatus.PAYMENT_COMPLETED)
            throw new RuntimeException("Invalid state jump , order not been offered for you to reject");
        OrderStage newStage = new OrderStage(
                OrderStatus.RESTAURANT_REJECTED, true, msg
        ) ;
        updateOrderStage(order, newStage);
        paymentConnection.initiateRefund(
                new RefundRequest(order.getUserId(), List.of(orderId), UUID.randomUUID(), order.getAmount())
        );
        restaurantConnection.orderCancel(
                order.getOrderItemList().stream()
                        .map(CartItemInfoRequest::from)
                        .toList()
        );
        //
        stageRepository.save(newStage);
        orderRepository.save(order);
        OrderWrapper orderWrapper = OrderWrapper.from(order, false);
        notificationPublisher.createAndSendNotification(orderWrapper);
        return orderWrapper;
    }

    @Transactional
    public OrderWrapper restaurantComplete(UUID orderId) {
        Order order = orderRepository.lockById(orderId)
                .orElseThrow(
                        ()->(new ResourceNotFoundException("Order not found"))
                );
        OrderStage stage = stageRepository.findCurrentStageOfOrder(order)
                .orElseThrow(
                        ()->(new RuntimeException("No current stage for order"))
                );
        if(stage.getStatus()==OrderStatus.WAITING_FOR_PICKUP)
            return OrderWrapper.from(order, false);
        if(stage.getStatus()!=OrderStatus.PREPAIRING)
            throw new RuntimeException("Invalid stage jump , order not being prepared yet");
        OrderStage newStage = new OrderStage(
                OrderStatus.WAITING_FOR_PICKUP, true, "Restaurant Completed preperation"
        );
        updateOrderStage(order, newStage);
        stageRepository.save(newStage);
        orderRepository.save(order);
        notificationPublisher.createAndSendNotification(OrderWrapper.from(order, false));
        return OrderWrapper.from(order, false);
    }

    @Transactional
    public OrderWrapper orderPickedUp(UUID orderId, Duration deliveryDurationSeconds){
        Order order = orderRepository.lockById(orderId)
                .orElseThrow(
                        ()->(new ResourceNotFoundException("Order not found"))
                );
        OrderStage stage = stageRepository.findCurrentStageOfOrder(order)
                .orElseThrow(
                        ()->(new RuntimeException("No current stage for order"))
                );
        if(stage.getStatus()==OrderStatus.OUT_FOR_DELIVERY)
            return OrderWrapper.from(order, false);
        if(stage.getStatus()!=OrderStatus.WAITING_FOR_PICKUP)
            throw new RuntimeException("Invalid stage jump , order not being prepared yet");
        OrderStage newStage = new OrderStage(
                OrderStatus.OUT_FOR_DELIVERY, true, "Delivery Partner out for delivery"
        );
        //
        order.setEstimatedDeliveryTime(Instant.now().plus(deliveryDurationSeconds));
        updateOrderStage(order, newStage);
        stageRepository.save(newStage);
        orderRepository.save(order);
        OrderWrapper orderWrapper = OrderWrapper.from(order, false);
        notificationPublisher.createAndSendNotification(orderWrapper);
        return orderWrapper;
    }

    @Transactional
    public OrderWrapper orderDelivered(UUID orderId, String otp){
        Order order = orderRepository.lockById(orderId)
                .orElseThrow(
                        ()->(new ResourceNotFoundException("Order not found"))
                );
        OrderStage stage = stageRepository.findCurrentStageOfOrder(order)
                .orElseThrow(
                        ()->(new RuntimeException("No current stage for order"))
                );
        if(stage.getStatus()==OrderStatus.DELIVERED)
            return OrderWrapper.from(order, false);
        if(!otp.equalsIgnoreCase(order.getOtp()))
            throw new InvalidArgumentException("Otp did not match , delivery unsuccessfull , try again");
        if(stage.getStatus()!=OrderStatus.OUT_FOR_DELIVERY)
            throw new RuntimeException("Invalid stage jump , order not being prepared yet");
        OrderStage newStage = new OrderStage(
                OrderStatus.DELIVERED, true, "Order delivered"
        );
        //
        updateOrderStage(order, newStage);
        stageRepository.save(newStage);
        orderRepository.save(order);
        OrderWrapper orderWrapper = OrderWrapper.from(order, false);
        notificationPublisher.createAndSendNotification(orderWrapper);
        notificationConnection.stopDriverLocation(orderId.toString());
        return orderWrapper;
    }

    @Transactional
    public OrderWrapper assignDelivery(UUID orderId, UUID deliveryId) {
        Order order = orderRepository.lockById(orderId)
                .orElseThrow(
                        ()->(new ResourceNotFoundException("Order not found"))
                );
        OrderStage stage = stageRepository.findCurrentStageOfOrder(order)
                .orElseThrow(
                        ()->(new RuntimeException("No current stage for order"))
                );
        if(stage.getStatus()!=OrderStatus.PREPAIRING && stage.getStatus()!=OrderStatus.WAITING_FOR_PICKUP)
            throw new RuntimeException("Invalid stage to assign driver");
        order.setDeliveryId(deliveryId);
        orderRepository.save(order);
        return OrderWrapper.from(order, stage, false);
    }
}
