package io.eventuate.examples.tram.sagas.ordersandcustomers.orders.web;

import io.eventuate.examples.tram.sagas.ordersandcustomers.messaging.common.OrderDetails;
import io.eventuate.examples.tram.sagas.ordersandcustomers.messaging.createorder.CreateOrderSagaData;
import io.eventuate.examples.tram.sagas.ordersandcustomers.orders.domain.Order;
import io.eventuate.examples.tram.sagas.ordersandcustomers.orders.service.OrderSagaService;
import io.eventuate.examples.tram.sagas.ordersandcustomers.orders.webapi.CreateOrderRequest;
import io.eventuate.examples.tram.sagas.ordersandcustomers.orders.webapi.CreateOrderResponse;
import io.eventuate.examples.tram.sagas.ordersandcustomers.orders.webapi.GetOrderResponse;
import io.eventuate.tram.sagas.orchestration.SagaManager;
import io.eventuate.tram.sagas.orchestration.SagaManagerImpl;

import jakarta.enterprise.inject.Instance;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import java.util.Optional;

@Path("/orders")
public class OrderController {

  @Inject
  OrderSagaService orderSagaService;

  @PersistenceContext
  EntityManager entityManager;

  @Inject
  Instance<SagaManagerImpl<CreateOrderSagaData>> sagaManagers1;

  @Inject
  Instance<SagaManager<CreateOrderSagaData>> sagaManagers2;

  @POST
  public CreateOrderResponse createOrder(CreateOrderRequest createOrderRequest) {
    Order order = orderSagaService.createOrder(new OrderDetails(createOrderRequest.getCustomerId(), createOrderRequest.getOrderTotal()));
    return new CreateOrderResponse(order.getId());
  }

  @GET
  @Path("/{orderId}")
  @Transactional
  public GetOrderResponse getOrder(@PathParam("orderId")Long orderId) {
    return Optional.ofNullable(entityManager.find(Order.class, orderId))
            .map(order -> new GetOrderResponse(order.getId(), order.getState()))
            .orElseThrow(() -> new WebApplicationException(Response.Status.NOT_FOUND));
  }
}
