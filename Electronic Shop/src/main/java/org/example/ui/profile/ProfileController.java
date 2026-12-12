package org.example.ui.profile;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import org.example.factory.Factory;
import org.example.orders.address.Address;
import org.example.orders.address.AddressDao;
import org.example.orders.order.CancelOrderRequest;
import org.example.orders.order.Order;
import org.example.orders.order.OrderDao;
import org.example.orders.order_item.OrderItemDao;
import org.example.product.Product;
import org.example.product.ProductDao;
import org.example.review.ReviewDao;
import org.example.ui.app.AppLayoutController;
import org.example.ui.header.HeaderController;
import org.example.ui.product_detail.ProductDetailController;
import org.example.user.User;
import org.example.user.UserDao;
import org.example.user.UserSession;

import java.io.IOException;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class ProfileController {

    @FXML
    private VBox guestContainer;

    @FXML
    private VBox accountContainer;

    @FXML
    private Label nameLabel;

    @FXML
    private Label emailLabel;

    @FXML
    private Label phoneLabel;

    @FXML
    private Label birthDateLabel;

    @FXML
    private Label roleLabel;

    @FXML
    private Label roleDescription;

    @FXML
    private HeaderController headerController;

    @FXML
    private ScrollPane profileTab;

    @FXML
    private ScrollPane ordersTab;

    @FXML
    private VBox addressesContainer;

    @FXML
    private VBox ordersContainer;

    private AppLayoutController appLayoutController;

    private UserSession userSession;
    private AddressDao addressDao;
    private OrderDao orderDao;
    private OrderItemDao orderItemDao;
    private ProductDao productDao;
    private ReviewDao reviewDao;
    private UserDao userDao;

    @FXML
    private void initialize() {
        profileTab.setVisible(true);
        profileTab.setManaged(true);

        ordersTab.setVisible(true);
        ordersTab.setManaged(true);
    }

    @FXML
    private void addAddress() {
        showAddressDialog(null);
    }

    // Authentication
    @FXML
    private void openLogin() {
        AuthPageNavigator.openLogin(appLayoutController, this::refresh);
    }

    @FXML
    private void openRegister() {
        AuthPageNavigator.openRegister(appLayoutController, this::refresh);
    }

    @FXML
    private void logout() {
        userSession.logout();
        refresh();
    }

    @FXML
    private void deleteAccount() {
        User user = userSession.getCurrentUser();

        if (user == null) return;

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Delete account");
        confirmation.setHeaderText("Are you sure you want to delete your account?");
        confirmation.setContentText("Your account will be deleted. You will no longer be able to log in.");

        Optional<ButtonType> result = confirmation.showAndWait();

        if (result.isEmpty() || result.get() != ButtonType.OK) return;

        try {
            userDao.deactivate(user.id());

            userSession.logout();
            refresh();

            Alert success = new Alert(Alert.AlertType.INFORMATION);
            success.setTitle("Account deleted");
            success.setHeaderText(null);
            success.setContentText("Your account has been successfully deleted.");
            success.showAndWait();
        } catch (Exception e) {
            showError("Could not delete account: " + e.getMessage());
        }
    }

    public void setData(AppLayoutController appLayoutController) {
        this.appLayoutController = appLayoutController;

        userSession = Factory.INSTANCE.getUserSession();
        addressDao = Factory.INSTANCE.getAddressDao();
        orderDao = Factory.INSTANCE.getOrderDao();
        orderItemDao = Factory.INSTANCE.getOrderItemDao();
        productDao = Factory.INSTANCE.getProductDao();
        reviewDao = Factory.INSTANCE.getReviewDao();
        userDao = Factory.INSTANCE.getUserDao();

        headerController.configure(appLayoutController);

        refresh();
    }

    public void refresh() {
        User user = userSession.getCurrentUser();
        boolean loggedIn = user != null;

        guestContainer.setVisible(!loggedIn);
        guestContainer.setManaged(!loggedIn);

        accountContainer.setVisible(loggedIn);
        accountContainer.setManaged(loggedIn);

        if (!loggedIn) {
            addressesContainer.getChildren().clear();
            ordersContainer.getChildren().clear();
            return;
        }

        loadAddresses();
        loadOrders();

        nameLabel.setText((user.firstName() + " " + (user.lastName() == null ? "" : user.lastName())).trim());
        emailLabel.setText("Email: " + user.email());
        phoneLabel.setText("Phone: " + (user.phoneNumber() == null ? "Not provided" : user.phoneNumber()));
        birthDateLabel.setText("Birth date: " + (user.birthDate() == null ? "Not provided" : user.birthDate()));
        roleLabel.setText("Role: " + user.role());

        roleDescription.setText(switch (user.role()) {
            case USER -> "You can shop, manage your cart and view your orders.";
            case ADMIN -> "You have access to administration features.";
        });
    }

    // Addresses
    private void loadAddresses() {
        addressesContainer.getChildren().clear();

        User user = userSession.getCurrentUser();
        if (user == null) return;

        try {
            List<Address> addresses = addressDao.findActiveByUserId(user.id());

            if (addresses.isEmpty()) {
                addressesContainer.getChildren().add(new Label("You have no saved addresses."));
                return;
            }

            for (Address address : addresses) {
                try {
                    var loader = new FXMLLoader(getClass().getResource("AddressCard.fxml"));
                    Parent card = loader.load();

                    AddressCardController controller = loader.getController();
                    controller.setData(address, this::editAddress, this::deactivateAddress, this::reactivateAddress);

                    addressesContainer.getChildren().add(card);
                } catch (IOException e) {
                    showError("Could not load address card.");
                }
            }
        } catch (RuntimeException e) {
            showError("Could not load addresses: " + e.getMessage());
        }
    }

    private void editAddress(Address address) {
        showAddressDialog(address);
    }


    private void showAddressDialog(Address existingAddress) {
        try {
            var loader = new FXMLLoader(getClass().getResource("AddressDialog.fxml"));
            Parent content = loader.load();
            AddressDialogController controller = loader.getController();

            controller.setData(existingAddress);

            Dialog<Address> dialog = new Dialog<>();
            dialog.setTitle(existingAddress == null ? "Add address" : "Edit address");

            ButtonType saveButton = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);

            dialog.getDialogPane().getButtonTypes().addAll(saveButton, ButtonType.CANCEL);
            dialog.getDialogPane().setContent(content);

            // Do not close dialog if data is not valid
            dialog.getDialogPane()
                    .lookupButton(saveButton)
                    .addEventFilter(ActionEvent.ACTION, event -> {
                        if (!controller.isValid()) {
                            event.consume();
                            showError("Fill in all fields. Country code must have two letters.");
                        }
                    });

            dialog.setResultConverter(button -> button == saveButton
                    ? controller.buildAddress(userSession.getCurrentUser().id())
                    : null);

            dialog.showAndWait().ifPresent(address -> {
                if (existingAddress == null)
                    addressDao.create(address);
                else
                    addressDao.update(address);

                loadAddresses();
            });
        } catch (IOException e) {
            showError("Could not open address form.");
        } catch (RuntimeException e) {
            showError("Could not save address: " + e.getMessage());
        }
    }


    private void deactivateAddress(Address address) {
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Delete address");
        confirmation.setHeaderText("Delete this address?");
        confirmation.setContentText("The address will no longer be available for new orders.");

        confirmation.showAndWait().ifPresent(button -> {
            if (button == ButtonType.OK) {
                try {
                    addressDao.deactivate(address.id());
                    loadAddresses();
                } catch (RuntimeException e) {
                    showError("Could not delete address: " + e.getMessage());
                }
            }
        });
    }

    private void reactivateAddress(Address address) {
        try {
            addressDao.reactivate(address.id());
            loadAddresses();
        } catch (RuntimeException e) {
            showError("Could not delete address: " + e.getMessage());
        }
    }

    // Orders
    private void loadOrders() {
        ordersContainer.getChildren().clear();

        User user = userSession.getCurrentUser();
        if (user == null) return;

        try {
            List<Order> orders = orderDao
                    .findByUserId(user.id())
                    .stream()
                    .sorted(Comparator.comparing(
                            Order::createdAt, Comparator.nullsLast(Comparator.reverseOrder()))
                    ).toList();

            if (orders.isEmpty()) {
                ordersContainer.getChildren().add(new Label("You have no orders yet."));
                return;
            }

            for (Order order : orders) {
                try {
                    var loader = new FXMLLoader(getClass().getResource("OrderCard.fxml"));
                    Parent card = loader.load();

                    OrderCardController controller = loader.getController();
                    controller.setData(order, orderItemDao, this::openProduct, this::cancelOrder);

                    ordersContainer.getChildren().add(card);
                } catch (IOException e) {
                    showError("Could not load order card.");
                }
            }
        } catch (RuntimeException e) {
            showError("Could not load orders: " + e.getMessage());
        }
    }

    private void cancelOrder(Order order) {
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);

        confirmation.setTitle("Cancel order");
        confirmation.setHeaderText("Cancel order #" + order.id() + "?");
        confirmation.setContentText("The products will be returned to stock.");

        confirmation.showAndWait().ifPresent(button -> {
            if (button == ButtonType.OK) {
                try {
                    User user = userSession.getCurrentUser();

                    if (user == null) {
                        showError("You must be logged in.");
                        return;
                    }

                    Factory.INSTANCE.getRestClient().post(
                            "/orders/" + order.id() + "/cancel", new CancelOrderRequest(user.id()), Order.class
                    );

                    loadOrders();
                    appLayoutController.notifyProductsChanged();
                } catch (RuntimeException e) {
                    showError("Could not cancel order: " + e.getMessage());
                }
            }
        });
    }

    // Product navigation
    private void openProduct(Long productId) {
        try {
            Product product = productDao.findById(productId);

            var loader = new FXMLLoader(getClass().getResource("/org/example/ui/product_detail/ProductDetail.fxml"));
            Parent detailPage = loader.load();

            ProductDetailController controller = loader.getController();

            controller.setData(
                    product,
                    productDao,
                    reviewDao,
                    userDao,
                    appLayoutController
            );

            appLayoutController.navigateTo(detailPage);
        } catch (IOException e) {
            showError("Could not open product page.");
        } catch (RuntimeException e) {
            showError("Product is no longer available.");
        }
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
