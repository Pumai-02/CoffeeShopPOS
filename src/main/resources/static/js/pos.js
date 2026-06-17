const cart = new Map();
const formatter = new Intl.NumberFormat("en-US", { style: "currency", currency: "USD" });

function addToCart(button) {
    const id = button.dataset.id;
    const name = button.dataset.name;
    const price = Number(button.dataset.price);
    const existing = cart.get(id);
    cart.set(id, {
        id,
        name,
        price,
        quantity: existing ? existing.quantity + 1 : 1
    });
    renderCart();
}

function changeQuantity(id, delta) {
    const item = cart.get(id);
    if (!item) {
        return;
    }
    item.quantity += delta;
    if (item.quantity <= 0) {
        cart.delete(id);
    }
    renderCart();
}

function removeItem(id) {
    cart.delete(id);
    renderCart();
}

function renderCart() {
    const itemsContainer = document.getElementById("cartItems");
    const inputsContainer = document.getElementById("cartInputs");
    itemsContainer.innerHTML = "";
    inputsContainer.innerHTML = "";

    if (cart.size === 0) {
        itemsContainer.innerHTML = '<p class="text-muted">Select products to start an order.</p>';
    }

    let subtotal = 0;
    Array.from(cart.values()).forEach((item, index) => {
        subtotal += item.price * item.quantity;
        const row = document.createElement("div");
        row.className = "cart-item";
        row.innerHTML = `
            <div>
                <strong>${item.name}</strong>
                <div class="text-muted small">${formatter.format(item.price)} each</div>
                <button type="button" class="btn btn-link btn-sm p-0 text-danger" onclick="removeItem('${item.id}')">Remove</button>
            </div>
            <div class="qty-controls">
                <button type="button" onclick="changeQuantity('${item.id}', -1)">-</button>
                <span>${item.quantity}</span>
                <button type="button" onclick="changeQuantity('${item.id}', 1)">+</button>
            </div>
        `;
        itemsContainer.appendChild(row);

        inputsContainer.insertAdjacentHTML("beforeend", `
            <input type="hidden" name="items[${index}].productId" value="${item.id}">
            <input type="hidden" name="items[${index}].quantity" value="${item.quantity}">
        `);
    });

    const discount = Number(document.getElementById("discountInput").value || 0);
    const taxable = Math.max(0, subtotal - discount);
    const tax = taxable * 0.08;
    const total = taxable + tax;

    document.getElementById("subtotalText").textContent = formatter.format(subtotal);
    document.getElementById("taxText").textContent = formatter.format(tax);
    document.getElementById("totalText").textContent = formatter.format(total);
}

document.addEventListener("DOMContentLoaded", () => {
    document.getElementById("discountInput")?.addEventListener("input", renderCart);
    document.getElementById("orderForm")?.addEventListener("submit", (event) => {
        if (cart.size === 0) {
            event.preventDefault();
            alert("Please add at least one product to the cart.");
        }
    });
    renderCart();
});
