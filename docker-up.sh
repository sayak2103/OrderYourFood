docker compose up -d mysql redis kafka service-registry
sleep 20
docker compose up -d gateway
sleep 10
docker compose up -d user-service restaurant-service
sleep 15
docker compose up -d address-service cart-service
sleep 20
docker compose up -d order-service payment-service
sleep 20
docker compose up -d delivery-service notification-service
