<?php
require_once "common.php";
$data = loadData();

if ($_SERVER["REQUEST_METHOD"] === "GET") {
    sendJson($data["sales"]);
}

$productName = trim($_POST["product_name"] ?? "");
$customerName = trim($_POST["customer_name"] ?? "");
$quantity = (int)($_POST["quantity"] ?? 0);
$price = (float)($_POST["price"] ?? 0);
$discount = (int)($_POST["discount"] ?? 0);
$total = (float)($_POST["total"] ?? 0);
$payment = trim($_POST["payment_method"] ?? "");

if ($productName === "" || $quantity <= 0) {
    reply(false, "Please send a product and a valid quantity");
}
if ($customerName === "") {
    $customerName = "Walk-in customer";
}

// Find the product by name
$index = -1;
foreach ($data["products"] as $i => $p) {
    if (strcasecmp($p["name"], $productName) === 0) {
        $index = $i;
        break;
    }
}

if ($index === -1) {
    reply(false, "Product not found");
}
if ($data["products"][$index]["quantity"] < $quantity) {
    reply(false, "Not enough stock");
}

// Reduce stock and save the sale
$data["products"][$index]["quantity"] -= $quantity;
$data["sales"][] = [
    "id" => nextId($data["sales"]),
    "product_name" => $data["products"][$index]["name"],
    "customer_name" => $customerName,
    "quantity" => $quantity,
    "price" => $price,
    "discount" => $discount,
    "total" => $total,
    "payment_method" => $payment,
    "date_time" => date("Y-m-d H:i:s")
];
saveData($data);
reply(true, "Sale completed");