// Find the parts of the page that this file changes.
const messageEl = document.getElementById('message');

//The three pages
const inventoryPage = document.getElementById("inventory-page");
const itemPage = document.getElementById("item-page");
const transactionPage = document.getElementById("transaction-page");

//inventory-page
const shipmentForm = document.getElementById("shipment-form");
const shipmentItemInput = document.getElementById("shipment-item");
const shipmentQuantityInput = document.getElementById("shipment-quantity");

const purchaseForm = document.getElementById("purchase-form");
const purchaseItemInput = document.getElementById("purchase-item");
const purchaseQuantityInput = document.getElementById("purchase-quantity");

const inStockItemsEl = document.getElementById("in-stock-items");
const inStockEmpty = document.getElementById("in-stock-empty");

const outOfStockItemsEl = document.getElementById("out-of-stock-items");
const outOfStockEmpty = document.getElementById("out-of-stock-empty");

const historyEl = document.getElementById("history");
const historyEmpty = document.getElementById("history-empty");

//item-page
const itemBackBtn = document.getElementById("item-back-btn");

const itemNameHeader = document.getElementById("item-name");

const itemQuantity = document.getElementById("item-quantity");
const itemReceived = document.getElementById("item-received");
const itemSold = document.getElementById("item-sold");

const renameForm = document.getElementById("rename-form");
const renameItemInput = document.getElementById("rename-item");

const itemHistoryEl = document.getElementById("item-history");

//transaction-page
const transactionBackBtn = document.getElementById("transaction-back-btn");

const transactionIndex = document.getElementById("transaction-index");
const transactionDetails = document.getElementById("transaction-details");
const transactionItemBtn = document.getElementById("transaction-item-btn");
const transactionItemQuantity = document.getElementById("transaction-item-quantity");

const correctForm = document.getElementById("correct-form");
const correctItemInput = document.getElementById("correct-item");

// The variables the page is showing
let shownItem = null;
let shownTransactionIndex = null;
let shownTransactionItem = null;

function showMessage(message) {
    messageEl.textContent = message || '';
}

// The app has three pages, and exactly one is visible at a time. The hidden
// property is what makes an element appear or disappear.
function showOnly(page) {
    inventoryPage.hidden = page !== inventoryPage;
    itemPage.hidden = page !== itemPage;
    transactionPage.hidden = page !== transactionPage;
}

// A button made by code, for something that is only known once the server has
// answered. The function runs when it is clicked.
function makeButton(text, onClick) {
    const buttonEl = document.createElement('button');
    buttonEl.textContent = text;
    buttonEl.addEventListener('click', onClick);
    return buttonEl;
}

// Asks the server for data. If that fails, shows why and returns null.
async function getJson(path) {
    let response;
    let data;
    try {
        response = await fetch(path);
        data = await response.json();
    } catch (err) {
        showMessage('Could not reach server: ' + err);
        return null;
    }

    if (!response.ok || data.status !== 'SUCCESS') {
        showMessage(data.message || 'Request failed.');
        return null;
    }
    return data;
}

// Sends the fields to path. If that fails, shows why and returns null.
// A request that has nothing to send passes {} for the fields.
async function postFields(path, fields) {
    let response;
    let data;
    try {
        response = await fetch(path, {
            method: 'POST',
            body: new URLSearchParams(fields),
        });
        data = await response.json();
    } catch (err) {
        showMessage('Could not reach server: ' + err);
        return null;
    }

    if (!response.ok || data.status !== 'SUCCESS') {
        showMessage(data.message || 'Request failed.');
        return null;
    }
    return data;
}

// ---- The Inventory Page ----

// Draws the inventory - use renderState just for the inventory page
function renderInventoryState(data) {
    inStockItemsEl.textContent = "";
    outOfStockItemsEl.textContent = "";
    historyEl.textContent = "";

    //get each element from the array Items (java map)
    for (const i of data.items) {
        const itemEl = document.createElement('li');

        itemEl.appendChild(
            makeButton(i.item, () => handleItemClick(i.item)));
        itemEl.append(": " + i.quantity);

        if (i.quantity > 0) {
            inStockItemsEl.appendChild(itemEl);
        } else {
            outOfStockItemsEl.appendChild(itemEl);
        }
    }

    //get each element from the array history
    for (const t of data.history) {
        const transactionEl = document.createElement('li');
        
        let type;
        let quantityStr;
        if (t.change > 0) {
            type = "Shipment";
            quantityStr = "+" + t.change;
        } else {
            type = "Purchase";
            quantityStr = t.change;
        }

        transactionEl.appendChild(
            makeButton(type+": "+quantityStr+" "+t.item, () => handleTransactionClick(t.index)));
        
        historyEl.append(transactionEl);
    }

    inStockEmpty.hidden = inStockItemsEl.children.length > 0;
    outOfStockEmpty.hidden = outOfStockItemsEl.children.length > 0;
    historyEmpty.hidden = historyEl.children.length > 0;
}

async function showInventoryPage() {
    const data = await getJson('/api/state');
    if (!data) {
        return;
    }
    renderInventoryState(data);
    showOnly(inventoryPage);
}

// ---- The Item Page ----

// Draws the Item Page
function renderItemState(data) {
    itemNameHeader.textContent = data.item;
    itemQuantity.textContent = data.quantity;
    itemReceived.textContent = data.received;
    itemSold.textContent = data.sold;

    shownItem = data.item;
    renameItemInput.value = "";
    itemHistoryEl.textContent = "";

    //data from server, newest to oldest
    for (const t of data.history) {
        const transactionEl = document.createElement("li");

        let type;
        let quantityStr;
        if (t.change > 0) {
            type = "Shipment";
            quantityStr = "+" + t.change;
        } else {
            type = "Purchase";
            quantityStr = t.change;
        }

        transactionEl.appendChild(
            makeButton(type+": "+quantityStr+" "+t.item, () => handleTransactionClick(t.index)));
        itemHistoryEl.append(transactionEl);
    }
}

// Shows the Item Page
async function showItemPage(item) {
    const data = await getJson('/api/item?name=' + encodeURIComponent(item));
    if (!data) {
        return;
    }
    renderItemState(data);
    showOnly(itemPage);
}

// ---- The Transaction Page ----

// Draws the Transaction Page
function renderTransactionState(data) {
    transactionIndex.textContent = data.index;
    transactionItemBtn.textContent = data.item;
    transactionItemQuantity.textContent = data.quantity;

    let type;
    let quantityStr;
    if (data.change > 0) {
        type = "Shipment";
        quantityStr = "+" + data.change;
    } else {
        type = "Purchase";
        quantityStr = data.change;
    }

    transactionDetails.textContent = type + ": " + quantityStr + " " + data.item;

    shownTransactionIndex = data.index;
    shownTransactionItem = data.item;

    correctItemInput.value = "";
}

// Shows the Transaction Page
async function showTransactionPage(index) {
    const data = await getJson('/api/transaction?index=' + encodeURIComponent(index));
    if (!data) {
        return;
    }
    renderTransactionState(data);
    showOnly(transactionPage);
}

// ---- What happens when the user does something ----

function handleItemClick(item) {
    showMessage('');
    showItemPage(item);
}

function handleTransactionClick(index) {
    showMessage('');
    showTransactionPage(index);
}

// Both the item page and the transaction page have a Back button, and both go back
// to the inventory page.
function handleBack() {
    showMessage('');
    showInventoryPage();
}

async function handleShipment(event) {
    const form = event.currentTarget;
    //prevents default page reload
    event.preventDefault();

    const data = await postFields('/api/shipment', {
        item: shipmentItemInput.value,
        quantity: shipmentQuantityInput.value
    });
    if (data) {
        renderInventoryState(data);
        showMessage(data.message);
        form.reset();
    }
}

async function handlePurchase(event) {
    const form = event.currentTarget;
    //prevents default page reload
    event.preventDefault();

    const data = await postFields('/api/purchase', {
        item: purchaseItemInput.value,
        quantity: purchaseQuantityInput.value
    });
    if (data) {
        renderInventoryState(data);
        showMessage(data.message);
        form.reset();
    }
}

async function handleRename(event) {
    //prevents default page reload
    event.preventDefault();

    //save so it does not get changed in mid way
    const newItem = renameItemInput.value;
    const data = await postFields('/api/rename', {
        oldItem: shownItem,
        newItem: newItem
    });
    if (data) {
        await showItemPage(newItem);
        showMessage(data.message);
    }
}

async function handleCorrect(event) {
    //prevents default page reload
    event.preventDefault();

    const data = await postFields('/api/correct', {
        index: shownTransactionIndex,
        quantity: correctItemInput.value
    });
    if (data) {
        await showTransactionPage(shownTransactionIndex);
        showMessage(data.message);
    }
}

async function handleTransactionItemClick() {
    handleItemClick(shownTransactionItem);
}

// Connect each button to the function that handles it.
// each form uses the 'submit' button for submission - makeButton is used in the functions
shipmentForm.addEventListener('submit', handleShipment);
purchaseForm.addEventListener('submit', handlePurchase);
renameForm.addEventListener('submit', handleRename);
correctForm.addEventListener('submit', handleCorrect);

//for buttons
itemBackBtn.addEventListener('click', handleBack);
transactionBackBtn.addEventListener('click', handleBack);
transactionItemBtn.addEventListener('click', handleTransactionItemClick);

//at start
showInventoryPage();