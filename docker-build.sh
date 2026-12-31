#!/bin/bash
set -e
set -a
source .env
set +a

SERVICES=(
  "ServiceRegistry:$DISCOVERY_SERVICE_IMAGE_NAME:$DISCOVERY_SERVICE_TAG"
  "Gateway:$GATEWAY_SERVICE_IMAGE_NAME:$GATEWAY_SERVICE_TAG"
  "UserService:$USER_SERVICE_IMAGE_NAME:$USER_SERVICE_TAG"
  "RestaurantService:$RESTAURANT_SERVICE_IMAGE_NAME:$RESTAURANT_SERVICE_TAG"
  "AddressService:$ADDRESS_SERVICE_IMAGE_NAME:$ADDRESS_SERVICE_TAG"
  "CartService:$CART_SERVICE_IMAGE_NAME:$CART_SERVICE_TAG"
  "OrderService:$ORDER_SERVICE_IMAGE_NAME:$ORDER_SERVICE_TAG"
  "PaymentService:$PAYMENT_SERVICE_IMAGE_NAME:$PAYMENT_SERVICE_TAG"
  "DeliveryService:$DELIVERY_SERVICE_IMAGE_NAME:$DELIVERY_SERVICE_TAG"
  "NotificationService:$NOTIFICATION_SERVICE_IMAGE_NAME:$NOTIFICATION_SERVICE_TAG"
)

TARGET="$1"

for entry in "${SERVICES[@]}"; do
  IFS=":" read -r folder image tag <<< "$entry"

  if [ -n "$TARGET" ] && [ "$folder" != "$TARGET" ]; then
    continue
  fi

  full_tag="$DOCKER_HUB_USERNAME/$image:$tag"
  echo "=== Building & Pushing $folder -> $full_tag ==="
  docker build --platform linux/amd64 -t "$full_tag" "./$folder"
  docker push "$full_tag"
done
