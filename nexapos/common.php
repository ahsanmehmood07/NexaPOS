<?php
header("Content-Type: application/json");
ini_set("display_errors", 0);
date_default_timezone_set("Asia/Karachi");

define("DATA_FILE", __DIR__ . "/data.json");

// Reads data.json and returns it as a PHP array
function loadData() {
    $empty = ["products" => [], "customers" => [], "sales" => [], "purchases" => []];
    if (!file_exists(DATA_FILE)) {
        return $empty;
    }
    $data = json_decode(file_get_contents(DATA_FILE), true);
    if (!is_array($data)) {
        return $empty;
    }
    foreach ($empty as $key => $value) {
        if (!isset($data[$key])) {
            $data[$key] = [];
        }
    }
    return $data;
}

// Writes the PHP array back into data.json
function saveData($data) {
    file_put_contents(DATA_FILE, json_encode($data, JSON_PRETTY_PRINT), LOCK_EX);
}

// Prints JSON and stops the script
function sendJson($array) {
    echo json_encode($array);
    exit;
}

// Standard reply for every POST: {"success":..., "message":...}
function reply($success, $message) {
    sendJson(["success" => $success, "message" => $message]);
}

// Next free id for a list of records
function nextId($list) {
    $max = 0;
    foreach ($list as $item) {
        if (isset($item["id"]) && $item["id"] > $max) {
            $max = $item["id"];
        }
    }
    return $max + 1;
}