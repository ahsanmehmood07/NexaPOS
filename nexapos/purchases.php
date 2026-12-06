<?php
require_once "common.php";
$data = loadData();

if ($_SERVER["REQUEST_METHOD"] === "GET") {
    sendJson($data["purchases"]);
}

$productName = trim($_POST["product_name"] ?? "");
$quantity = (int)($_POST["quantity"] ?? 0);
$price = (float)($_POST["price"] ?? 0);
$total = (float)($_POST["total"] ?? 0);
$status = trim($_POST["payment_status"] ?? "");

if ($productName === "" || $quantity <= 0) {
    reply(false, "Please send a product and a valid quantity");
}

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

// Increase stock and update the purchase price
$data["products"][$index]["quantity"] += $quantity;
$data["products"][$index]["purchase_price"] = $price;

$data["purchases"][] = [
    "id" => nextId($data["purchases"]),
    "product_name" => $data["products"][$index]["name"],
    "quantity" => $quantity,
    "price" => $price,
    "total" => $total,
    "payment_status" => $status,
    "date_time" => date("Y-m-d H:i:s")
];
saveData($data);
reply(true, "Purchase saved");