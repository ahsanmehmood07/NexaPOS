<?php
require_once "common.php";
$data = loadData();

if ($_SERVER["REQUEST_METHOD"] === "GET") {
    sendJson($data["customers"]);
}

$name = trim($_POST["name"] ?? "");
$phone = trim($_POST["phone"] ?? "");
$address = trim($_POST["address"] ?? "");
$type = trim($_POST["type"] ?? "");

if ($name === "" || $phone === "" || $address === "" || $type === "") {
    reply(false, "Please fill in all fields");
}

$data["customers"][] = [
    "id" => nextId($data["customers"]),
    "name" => $name,
    "phone" => $phone,
    "address" => $address,
    "type" => $type
];
saveData($data);
reply(true, "Customer added");