<?php
require_once "common.php";
$data = loadData();

// GET: send all products
if ($_SERVER["REQUEST_METHOD"] === "GET") {
    sendJson($data["products"]);
}

$action = $_POST["action"] ?? "";

if ($action === "add") {
    $name = trim($_POST["name"] ?? "");
    $category = trim($_POST["category"] ?? "");

    if ($name === "" || $category === "") {
        reply(false, "Please fill in all fields");
    }

    // Reject a duplicate name
    foreach ($data["products"] as $p) {
        if (strcasecmp($p["name"], $name) === 0) {
            reply(false, "Product already exists");
        }
    }

    $data["products"][] = [
        "id" => nextId($data["products"]),
        "name" => $name,
        "category" => $category,
        "sale_price" => (float)($_POST["sale_price"] ?? 0),
        "purchase_price" => (float)($_POST["purchase_price"] ?? 0),
        "quantity" => (int)($_POST["quantity"] ?? 0),
        "taxable" => filter_var($_POST["taxable"] ?? "false", FILTER_VALIDATE_BOOLEAN)
    ];
    saveData($data);
    reply(true, "Product added");
}

if ($action === "delete") {
    $id = (int)($_POST["id"] ?? 0);
    $found = false;
    $kept = [];

    foreach ($data["products"] as $p) {
        if ($p["id"] == $id) {
            $found = true;
        } else {
            $kept[] = $p;
        }
    }

    if (!$found) {
        reply(false, "Product not found");
    }
    $data["products"] = $kept;
    saveData($data);
    reply(true, "Product deleted");
}

reply(false, "Unknown action");