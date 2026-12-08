package org.example.ui.profile;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

import org.example.orders.order.Order;
import org.example.orders.order_item.OrderItem;
import org.example.orders.order_item.OrderItemDao;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.function.Consumer;

public class OrderCardController {

    @FXML
    private Label orderIdLabel;

    @FXML
    private Label statusLabel;

    @FXML
    private Label dateLabel;

    @FXML
    private Label totalLabel;

    @FXML
    private Button detailsButton;

    @FXML
    private Button cancelButton;

    @FXML
    private VBox detailsContainer;

    private Order order;
    private OrderItemDao orderItemDao;

    private Consumer<Long> onOpenProduct;
    private Consumer<Order> onCancel;

    private boolean detailsLoaded = false;

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm").withZone(ZoneId.systemDefault());

    public void setData(
            Order order,
            OrderItemDao orderItemDao,
            Consumer<Long> onOpenProduct,
            Consumer<Order> onCancel
    ) {
        this.order = order;
        this.orderItemDao = orderItemDao;
        this.onOpenProduct = onOpenProduct;
        this.onCancel = onCancel;

        orderIdLabel.setText("Order #" + order.id());
        statusLabel.setText(order.status().toString());

        dateLabel.setText(order.createdAt() == null ? "" : "Created: " + DATE_FORMAT.format(order.createdAt()));
        totalLabel.setText("Total: " + order.totalPrice() + " €");

        boolean canCancel = order.status() == Order.OrderStatus.PENDING;

        cancelButton.setVisible(canCancel);
        cancelButton.setManaged(canCancel);
    }

    @FXML
    private void toggleDetails() {
        boolean show = !detailsContainer.isVisible();

        if (show && !detailsLoaded) loadOrderItems();

        detailsContainer.setVisible(show);
        detailsContainer.setManaged(show);

        detailsButton.setText(show ? "Hide details" : "Details");
    }

    private void loadOrderItems() {
        detailsContainer.getChildren().clear();

        List<OrderItem> items = orderItemDao.findByOrderId(order.id());
        if (items.isEmpty()) {
            detailsContainer.getChildren().add(new Label("No products in this order."));
            detailsLoaded = true;
            return;
        }

        for (OrderItem item : items) {
            Button productButton = new Button(item.productName() + "  × " + item.quantity() + "  —  " + item.price() + " €");

            productButton.setMaxWidth(Double.MAX_VALUE);
            productButton.setOnAction(event -> {
                if (onOpenProduct != null) onOpenProduct.accept(item.productId());
            });

            detailsContainer.getChildren().add(productButton);
        }
        detailsLoaded = true;
    }

    @FXML
    private void cancelOrder() {
        if (onCancel != null) onCancel.accept(order);
    }
}
