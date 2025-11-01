package org.example;

import javafx.application.Application;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.collections.FXCollections;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;



import java.io.*;
import java.net.Socket;

public class SSH extends Application {
    private static final String HOST = Credentials.HOST;
    private static final int PORT = Credentials.PORT;
    private Stage primaryStage;
    private TableView<Product> productTable = new TableView<>();
    private BufferedReader in;
    private PrintWriter out;
    private Socket socket;

    private final List<Product> cartItems = new ArrayList<>();

    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        primaryStage.setTitle("SSH Cloud Grocery");

        try {
            socket = new Socket(HOST, PORT);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);

            showMainPage(primaryStage);

            Thread serverResponseThread = new Thread(() -> {
                try {
                    String serverResponse;

                    while ((serverResponse = in.readLine()) != null) {

                        if (serverResponse.contains("User registered!")) {
                            final String finalServerResponse = serverResponse;
                            javafx.application.Platform.runLater(() -> {
                                showAlert(Alert.AlertType.INFORMATION, "Registration Success", finalServerResponse);
                                showMainPage(primaryStage);
                            });
                        }
                        else if (serverResponse.contains("Login successful!")) {
                            javafx.application.Platform.runLater(() -> {
                                showMenuPage(primaryStage);
                            });
                        }
                        else if (serverResponse.contains("Invalid input") || serverResponse.contains("User already exists")
                                || serverResponse.contains("Registration failed") || serverResponse.contains("Login failed")) {

                            final String finalServerResponse = serverResponse;
                            javafx.application.Platform.runLater(() -> {
                                showAlert(Alert.AlertType.ERROR, "Operation Failed", finalServerResponse);
                            });
                        }
                        else if (serverResponse.contains("Back to main page.") || serverResponse.contains("Goodbye!")) {
                            break;
                        }
                    }
                } catch (IOException e) {
                    System.err.println("An error occurred while reading server response: " + e.getMessage());
                }
            });
            serverResponseThread.start();

        } catch (IOException e) {
            System.err.println("Failed to connect to server: " + e.getMessage());
        }
    }

    private void showMainPage(Stage primaryStage) {

        GridPane gridPane = new GridPane();
        gridPane.setAlignment(Pos.CENTER);
        gridPane.setPadding(new Insets(10));
        gridPane.setHgap(10);
        gridPane.setVgap(10);

        Label label = new Label("Welcome to SSH Cloud Grocery.");
        Button registerButton = new Button("Enter '1' to register");
        Button loginButton = new Button("Enter '2' to login");
        Button exitButton = new Button("Enter '3' to exit");

        gridPane.add(label, 0, 0, 2, 1);
        gridPane.add(registerButton, 0, 1);
        gridPane.add(loginButton, 0, 2);
        gridPane.add(exitButton, 0, 3);

        registerButton.setOnAction(event -> showRegisterPage(primaryStage));
        loginButton.setOnAction(event -> showLoginPage(primaryStage));
        exitButton.setOnAction(event -> System.exit(0));

        Scene scene = new Scene(gridPane, 300, 250);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void showRegisterPage(Stage primaryStage) {

        GridPane gridPane = new GridPane();
        gridPane.setAlignment(Pos.CENTER);
        gridPane.setPadding(new Insets(10));
        gridPane.setHgap(10);
        gridPane.setVgap(10);

        Label usernameLabel = new Label("Username:");
        TextField usernameField = new TextField();

        Label passwordLabel = new Label("Password:");
        PasswordField passwordField = new PasswordField();

        Label addressLabel = new Label("House ID:");
        TextField addressField = new TextField();

        Button registerButton = new Button("Register");

        gridPane.add(usernameLabel, 0, 0);
        gridPane.add(usernameField, 1, 0);
        gridPane.add(passwordLabel, 0, 1);
        gridPane.add(passwordField, 1, 1);
        gridPane.add(addressLabel, 0, 2);
        gridPane.add(addressField, 1, 2);
        gridPane.add(registerButton, 1, 3);

        registerButton.setOnAction(event -> {
            String username = usernameField.getText();
            String password = passwordField.getText();
            String houseId = addressField.getText();

            sendRegisterRequest(username, password, houseId);
        });

        Scene scene = new Scene(gridPane, 300, 250);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void sendRegisterRequest(String username, String password, String houseId) {
        out.println("1");
        out.println(username);
        out.println(password);
        out.println(houseId);
    }

    private void showMenuPage(Stage primaryStage) {

        GridPane gridPane = new GridPane();
        gridPane.setAlignment(Pos.CENTER);
        gridPane.setPadding(new Insets(10));
        gridPane.setHgap(10);
        gridPane.setVgap(10);

        Label menuLabel = new Label("===== SSH Cloud Grocery Menu =====");
        Button viewProductsButton = new Button("1. View Products");
        Button shoppingCartButton = new Button("2. My Shopping Cart and Group");
        Button backButton = new Button("3. Back to Main Page");
        Button exitButton = new Button("4. Exit");

        gridPane.add(menuLabel, 0, 0, 2, 1);
        gridPane.add(viewProductsButton, 0, 1);
        gridPane.add(shoppingCartButton, 0, 2);
        gridPane.add(backButton, 0, 3);
        gridPane.add(exitButton, 0, 4);

        viewProductsButton.setOnAction(event -> {
            showProductPage(primaryStage);
        });

        shoppingCartButton.setOnAction(event -> {
            showShoppingCartAndGroupPage(primaryStage);
        });

        backButton.setOnAction(event -> showMainPage(primaryStage));
        exitButton.setOnAction(event -> System.exit(0));

        Scene scene = new Scene(gridPane, 300, 300);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void showShoppingCartAndGroupPage(Stage primaryStage) {

        GridPane gridPane = new GridPane();
        gridPane.setAlignment(Pos.CENTER);
        gridPane.setPadding(new Insets(10));
        gridPane.setHgap(10);
        gridPane.setVgap(10);

        Label label = new Label("===== My Shopping Cart and Group =====");
        Button shoppingCartButton = new Button("1. My Shopping Cart");
        Button myGroupButton = new Button("2. My Group");
        Button backButton = new Button("3. Back to Menu");

        gridPane.add(label, 0, 0, 2, 1);
        gridPane.add(shoppingCartButton, 0, 1);
        gridPane.add(myGroupButton, 0, 2);
        gridPane.add(backButton, 0, 3);

        shoppingCartButton.setOnAction(event -> {
            showShoppingCartPage(primaryStage);
        });

        myGroupButton.setOnAction(event -> {
            showGroupPage(primaryStage);
        });

        backButton.setOnAction(event -> showMenuPage(primaryStage));

        Scene scene = new Scene(gridPane, 300, 250);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void showGroupPage(Stage primaryStage) {

        GridPane gridPane = new GridPane();
        gridPane.setAlignment(Pos.CENTER);
        gridPane.setPadding(new Insets(10));
        gridPane.setHgap(10);
        gridPane.setVgap(10);

        Label label = new Label("===== My Group =====");
        Button joinGroupButton = new Button("1. Join a group");
        Button createGroupButton = new Button("2. Create a new group");
        Button backButton = new Button("3. Back to Previous");

        gridPane.add(label, 0, 0, 2, 1);
        gridPane.add(joinGroupButton, 0, 1);
        gridPane.add(createGroupButton, 0, 2);
        gridPane.add(backButton, 0, 3);

        joinGroupButton.setOnAction(event -> {
            promptForGroupID(primaryStage, "Join");
        });

        createGroupButton.setOnAction(event -> {
            createNewGroup(primaryStage);
        });

        backButton.setOnAction(event -> showShoppingCartAndGroupPage(primaryStage));

        Scene scene = new Scene(gridPane, 300, 250);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void listenForGroupResponse(Stage primaryStage) {
        try {
            String serverResponse;

            while ((serverResponse = in.readLine()) != null) {
                if (serverResponse.contains("You have successfully joined")) {
                    final String finalResponse = serverResponse;
                    javafx.application.Platform.runLater(() -> {
                        showAlert(Alert.AlertType.INFORMATION, "Group Joined", finalResponse);
                        showGroupPage(primaryStage);
                    });
                } else if (serverResponse.contains("Invalid group ID")) {
                    final String finalResponse = serverResponse;
                    javafx.application.Platform.runLater(() -> {
                        showAlert(Alert.AlertType.ERROR, "Error", finalResponse);
                        showGroupPage(primaryStage);
                    });
                } else if (serverResponse.contains("Group created successfully")) {
                    final String finalResponse = serverResponse;
                    javafx.application.Platform.runLater(() -> {
                        showAlert(Alert.AlertType.INFORMATION, "Group Created", finalResponse);
                        fetchAndDisplayGroupInfo(primaryStage);
                    });
                } else if (serverResponse.contains("Returning to previous page")) {
                    final String finalResponse = serverResponse;
                    javafx.application.Platform.runLater(() -> {
                        showAlert(Alert.AlertType.INFORMATION, "Returning", finalResponse);
                        showShoppingCartAndGroupPage(primaryStage);
                    });
                }
            }
        } catch (IOException e) {
            System.err.println("Error listening for group response: " + e.getMessage());
        }
    }

    private void fetchAndDisplayGroupInfo(Stage primaryStage) {
        out.println("GET_GROUP_DETAILS");

        String serverResponse = null;
        try {
            serverResponse = in.readLine();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        if (serverResponse != null && serverResponse.contains("Group ID | Group Name | Created by | Joined Users")) {
            String finalServerResponse = serverResponse;
            javafx.application.Platform.runLater(() -> {
                showGroupDetails(finalServerResponse, primaryStage);
            });
        }
    }

    private void showGroupDetails(String groupDetails, Stage primaryStage) {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Group Information");
        alert.setHeaderText("Group Details:");
        alert.setContentText(groupDetails);

        alert.showAndWait();
        showGroupPage(primaryStage);
    }



    private void promptForGroupID(Stage primaryStage, String action) {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle(action + " Group");
        dialog.setHeaderText("Enter group ID to " + action.toLowerCase() + ":");
        dialog.setContentText("Group ID:");

        Optional<String> result = dialog.showAndWait();
        result.ifPresent(groupID -> {
            if (!groupID.equals("\\q")) {

                out.println(groupID);
                listenForGroupResponse(primaryStage);
            } else {

                showGroupPage(primaryStage);
            }
        });
    }

    private void createNewGroup(Stage primaryStage) {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Create New Group");
        dialog.setHeaderText("Enter a name for your new group:");
        dialog.setContentText("Group Name:");

        Optional<String> result = dialog.showAndWait();
        result.ifPresent(groupName -> {

            out.println(groupName);
            listenForGroupResponse(primaryStage);
        });
    }

    private void showShoppingCartPage(Stage primaryStage) {
        GridPane gridPane = new GridPane();
        gridPane.setAlignment(Pos.CENTER);
        gridPane.setPadding(new Insets(10));
        gridPane.setHgap(10);
        gridPane.setVgap(10);

        Label cartLabel = new Label("========= Shopping Cart =========");

        TableView<Product> cartTable = new TableView<>();

        TableColumn<Product, Integer> itemNoCol = new TableColumn<>("Item No.");
        itemNoCol.setCellValueFactory(data -> new SimpleIntegerProperty(cartItems.indexOf(data.getValue()) + 1).asObject());

        TableColumn<Product, String> productIdCol = new TableColumn<>("Product ID");
        productIdCol.setCellValueFactory(new PropertyValueFactory<>("productId"));

        TableColumn<Product, String> productNameCol = new TableColumn<>("Product Name");
        productNameCol.setCellValueFactory(new PropertyValueFactory<>("name"));

        TableColumn<Product, Integer> quantityCol = new TableColumn<>("Quantity");
        quantityCol.setCellValueFactory(new PropertyValueFactory<>("quantity"));

        TableColumn<Product, Double> totalPriceCol = new TableColumn<>("Total Price");
        totalPriceCol.setCellValueFactory(data ->
                new SimpleDoubleProperty(data.getValue().getPrice() * data.getValue().getQuantity()).asObject());

        cartTable.getColumns().addAll(itemNoCol, productIdCol, productNameCol, quantityCol, totalPriceCol);
        cartTable.setItems(FXCollections.observableArrayList(cartItems));

        Button editButton = new Button("Edit Cart");
        Button backButton = new Button("Back to Previous Page");

        editButton.setOnAction(event -> showEditCartPage(primaryStage, cartItems, productTable));
        backButton.setOnAction(event -> showShoppingCartAndGroupPage(primaryStage));

        gridPane.add(cartLabel, 0, 0, 2, 1);
        gridPane.add(cartTable, 0, 1, 2, 1);
        gridPane.add(editButton, 0, 2);
        gridPane.add(backButton, 1, 2);

        Scene scene = new Scene(gridPane, 600, 400);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void showEditCartPage(Stage primaryStage, List<Product> cartItems, TableView<Product> cartTable) {
        GridPane gridPane = new GridPane();
        gridPane.setAlignment(Pos.CENTER);
        gridPane.setPadding(new Insets(10));
        gridPane.setHgap(10);
        gridPane.setVgap(10);

        Label editCartLabel = new Label("===== Edit Your Shopping Cart =====");

        Button addProductButton = new Button("Add Product");
        Button removeProductButton = new Button("Remove Product");
        Button backButton = new Button("Back to Cart");

        addProductButton.setOnAction(event -> {
            TextInputDialog dialog = new TextInputDialog();
            dialog.setTitle("Add Product");
            dialog.setHeaderText("Enter Product ID to Add");
            dialog.setContentText("Product ID:");

            Optional<String> result = dialog.showAndWait();
            result.ifPresent(productId -> {
                Product productToAdd = findProductById(productId);
                if (productToAdd != null) {
                    cartItems.add(productToAdd);
                    cartTable.setItems(FXCollections.observableArrayList(cartItems));
                    showAlert(Alert.AlertType.INFORMATION, "Product Added",
                            "You have added " + productToAdd.getName() + " to your cart.");
                } else {
                    showAlert(Alert.AlertType.ERROR, "Error", "Product ID not found!");
                }
            });
        });

        removeProductButton.setOnAction(event -> {
            TextInputDialog dialog = new TextInputDialog();
            dialog.setTitle("Remove Product");
            dialog.setHeaderText("Enter Product ID to Remove");
            dialog.setContentText("Product ID:");

            Optional<String> result = dialog.showAndWait();
            result.ifPresent(productId -> {
                Product productToRemove = findProductById(productId);
                if (productToRemove != null && cartItems.contains(productToRemove)) {
                    cartItems.remove(productToRemove);
                    cartTable.setItems(FXCollections.observableArrayList(cartItems));
                    showAlert(Alert.AlertType.INFORMATION, "Product Removed",
                            "You have removed " + productToRemove.getName() + " from your cart.");
                } else {
                    showAlert(Alert.AlertType.ERROR, "Error", "Product ID not found in your cart!");
                }
            });
        });

        backButton.setOnAction(event -> showShoppingCartPage(primaryStage));

        gridPane.add(editCartLabel, 0, 0, 2, 1);
        gridPane.add(addProductButton, 0, 1);
        gridPane.add(removeProductButton, 0, 2);
        gridPane.add(backButton, 1, 3);

        Scene scene = new Scene(gridPane, 600, 400);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private Product findProductById(String productId) {
        List<Product> allProducts = getAllAvailableProducts();
        for (Product product : allProducts) {
            if (product.getProductId().equals(productId)) {
                return product;
            }
        }
        return null;
    }

    private List<Product> getAllAvailableProducts() {
        List<Product> products = new ArrayList<>();
        products.add(new Product("300001", "Essential Broccoli", 1.0, 0.0, "in stock"));
        products.add(new Product("300002", "Essential Iceburg Lettuce", 0.95, 0.0, "in stock"));
        products.add(new Product("300003", "Essential Lemons", 0.35, 0.0, "in stock"));
        products.add(new Product("300004", "Essential Sweetcorn", 1.5, 0.0, "in stock"));
        products.add(new Product("300005", "Gressingham Corn Fed Poussin", 4.5, 0.0, "in stock"));
        products.add(new Product("300006", "Waitrose Green Seedless Grapes", 2.4, 0.8333, "in stock"));
        products.add(new Product("300007", "Waitrose Strawberries", 2.7, 0.0, "out of stock"));
        products.add(new Product("300008", "Baileys Original Irish Cream Liqueur 1L", 21.95, 0.4556, "out of stock"));
        return products;
    }


    private void showProductPage(Stage primaryStage) {

        GridPane gridPane = new GridPane();
        gridPane.setAlignment(Pos.CENTER);
        gridPane.setPadding(new Insets(10));
        gridPane.setHgap(10);
        gridPane.setVgap(10);

        Label productPageLabel = new Label("----- Products -----");

        productTable = new TableView<>();

        TableColumn<Product, String> productIdCol = new TableColumn<>("Product ID");
        productIdCol.setCellValueFactory(new PropertyValueFactory<>("productId"));

        TableColumn<Product, String> productNameCol = new TableColumn<>("Product Name");
        productNameCol.setCellValueFactory(new PropertyValueFactory<>("name"));

        TableColumn<Product, Double> priceCol = new TableColumn<>("Price");
        priceCol.setCellValueFactory(new PropertyValueFactory<>("price"));

        TableColumn<Product, Double> discountCol = new TableColumn<>("Discount");
        discountCol.setCellValueFactory(new PropertyValueFactory<>("discount"));

        TableColumn<Product, String> availabilityCol = new TableColumn<>("Availability");
        availabilityCol.setCellValueFactory(new PropertyValueFactory<>("availability"));

        productTable.getColumns().addAll(productIdCol, productNameCol, priceCol, discountCol, availabilityCol);

        Button editButton = new Button("Edit Cart");
        Button backButton = new Button("Back to Menu");


        editButton.setOnAction(event -> {
            showEditCartPage(primaryStage, cartItems, productTable);
        });

        backButton.setOnAction(event -> {
            showMenuPage(primaryStage);
        });

        gridPane.add(productPageLabel, 0, 0, 2, 1);
        gridPane.add(productTable, 0, 1, 2, 1);
        gridPane.add(editButton, 0, 2, 2, 1);
        gridPane.add(backButton, 0, 3, 2, 1);

        Scene scene = new Scene(gridPane, 500, 400);
        primaryStage.setScene(scene);
        primaryStage.show();

        List<Product> products = new ArrayList<>();
        products.add(new Product("300001", "Essential Broccoli", 1.0, 0.0, "in stock"));
        products.add(new Product("300002", "Essential Iceburg Lettuce", 0.95, 0.0, "in stock"));
        products.add(new Product("300003", "Essential Lemons", 0.35, 0.0, "in stock"));
        products.add(new Product("300004", "Essential Sweetcorn", 1.5, 0.0, "in stock"));
        products.add(new Product("300005", "Gressingham Corn Fed Poussin", 4.5, 0.0, "in stock"));
        products.add(new Product("300006", "Waitrose Green Seedless Grapes", 2.4, 0.8333, "in stock"));
        products.add(new Product("300007", "Waitrose Strawberries", 2.7, 0.0, "out of stock"));
        products.add(new Product("300008", "Baileys Original Irish Cream Liqueur 1L", 21.95, 0.4556, "out of stock"));

        updateProductTable(products);
    }

    private void updateProductTable(List<Product> products) {

        productTable.getItems().clear();
        productTable.getItems().addAll(products);
    }

    private void requestProductPage() {
        out.println("1");
    }

    public class Product {
        private String productId;
        private String name;
        private double price;
        private double discount;
        private String availability;
        private int quantity;

        public Product(String productId, String name, double price, double discount, String availability) {
            this.productId = productId;
            this.name = name;
            this.price = price;
            this.discount = discount;
            this.availability = availability;
        }

        public String getProductId() { return productId; }
        public String getName() { return name; }
        public double getPrice() { return price; }
        public double getDiscount() { return discount; }
        public String getAvailability() { return availability; }
        public int getQuantity() { return quantity; }
        public void setQuantity(int quantity) { this.quantity = quantity; }

    }

    private void showLoginPage(Stage primaryStage) {

        GridPane gridPane = new GridPane();
        gridPane.setAlignment(Pos.CENTER);
        gridPane.setPadding(new Insets(10));
        gridPane.setHgap(10);
        gridPane.setVgap(10);

        Label usernameLabel = new Label("Username:");
        TextField usernameField = new TextField();

        Label passwordLabel = new Label("Password:");
        PasswordField passwordField = new PasswordField();

        Button loginButton = new Button("Login");

        gridPane.add(usernameLabel, 0, 0);
        gridPane.add(usernameField, 1, 0);
        gridPane.add(passwordLabel, 0, 1);
        gridPane.add(passwordField, 1, 1);
        gridPane.add(loginButton, 1, 2);

        loginButton.setOnAction(event -> {
            String username = usernameField.getText();
            String password = passwordField.getText();

            sendLoginRequest(username, password);
        });

        Scene scene = new Scene(gridPane, 300, 200);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void sendLoginRequest(String username, String password) {
        out.println("2");
        out.println(username);
        out.println(password);

        new Thread(() -> {
            try {
                String response = in.readLine();
                System.out.println("Server response: " + response);

                if (response != null && response.contains("Login successful! Continue to menu? y/n")) {
                    javafx.application.Platform.runLater(() -> {
                        showMenuPage(primaryStage);
                        System.out.println("Switching to menu page...");
                    });
                } else {
                    javafx.application.Platform.runLater(() -> {
                        showAlert(Alert.AlertType.ERROR, "Login Failed", response);
                    });
                }
            } catch (IOException e) {
                javafx.application.Platform.runLater(() -> {
                    showAlert(Alert.AlertType.ERROR, "Error", "Failed to communicate with the server.");
                });
            }
        }).start();

    }



    private void showAlert(Alert.AlertType alertType, String title, String message) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }



    public static void main(String[] args) {
        launch(args);
    }
}
