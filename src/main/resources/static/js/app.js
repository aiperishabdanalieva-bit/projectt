// Small UI helpers for the store. The site also works without JavaScript.
document.addEventListener('DOMContentLoaded', () => {

    // Filters that submit their form as soon as they change
    document.querySelectorAll('[data-autosubmit]').forEach(el => {
        el.addEventListener('change', () => (el.form || el.closest('form')).submit());
    });

    // Quantity steppers ( − [n] + )
    document.querySelectorAll('[data-qty]').forEach(box => {
        const input = box.querySelector('input');
        const autoSubmit = box.hasAttribute('data-autosubmit-qty');
        box.querySelectorAll('[data-step]').forEach(btn => {
            btn.addEventListener('click', () => {
                const min = Number(input.min || 0);
                const max = input.max ? Number(input.max) : Infinity;
                const next = Math.min(max, Math.max(min, Number(input.value || 0) + Number(btn.dataset.step)));
                if (next !== Number(input.value)) {
                    input.value = next;
                    if (autoSubmit) input.form.submit();
                }
            });
        });
        if (autoSubmit) input.addEventListener('change', () => input.form.submit());
    });

    // Admin product form: show only the fields of the chosen category
    const typeSwitch = document.querySelector('[data-type-switch]');
    if (typeSwitch) {
        const update = () => {
            const checked = typeSwitch.querySelector('input:checked');
            const type = checked ? checked.value : 'SMARTPHONE';
            document.querySelectorAll('[data-type]').forEach(block => {
                const active = block.dataset.type === type;
                block.classList.toggle('hidden', !active);
                block.querySelectorAll('input, select').forEach(i => i.disabled = !active);
            });
        };
        typeSwitch.addEventListener('change', update);
        update();
    }

    // Checkout: address field, live total and card preview
    const checkout = document.getElementById('checkout');
    if (checkout) {
        const products = Number(checkout.dataset.products);
        const shipping = Number(checkout.dataset.shipping);
        const money = v => '$' + v.toLocaleString('en-US', {minimumFractionDigits: 2, maximumFractionDigits: 2});
        const addressField = document.getElementById('address-field');
        const address = document.getElementById('deliveryAddress');
        const region = document.getElementById('region');

        const updateDelivery = () => {
            const home = checkout.querySelector('input[name="deliveryOption"]:checked')?.value === 'HOME_DELIVERY';
            addressField.classList.toggle('hidden', !home);
            address.required = home;
            // same formula as OrderService: shipping of the products x coefficient of the region
            const coef = Number(region.selectedOptions[0]?.dataset.coef || 1);
            const fee = Math.round(shipping * coef * 100) / 100;
            document.getElementById('sum-shipping').textContent = home ? money(fee) : 'Free';
            document.getElementById('sum-total').textContent = money(products + (home ? fee : 0));
        };
        checkout.querySelectorAll('input[name="deliveryOption"]').forEach(r => r.addEventListener('change', updateDelivery));
        region.addEventListener('change', updateDelivery);
        updateDelivery();

        const number = document.getElementById('cardNumber');
        const holder = document.getElementById('cardHolder');
        const exp = document.getElementById('expiryDate');
        number.addEventListener('input', () => {
            const digits = number.value.replace(/\D/g, '').slice(0, 16);
            number.value = digits.replace(/(\d{4})(?=\d)/g, '$1 ');
            const shown = (digits + '•'.repeat(16 - digits.length)).replace(/(.{4})(?=.)/g, '$1 ');
            document.getElementById('cv-number').textContent = shown;
        });
        holder.addEventListener('input', () => {
            document.getElementById('cv-holder').textContent = holder.value.toUpperCase() || 'CARDHOLDER NAME';
        });
        exp.addEventListener('input', () => {
            let v = exp.value.replace(/\D/g, '').slice(0, 4);
            if (v.length > 2) v = v.slice(0, 2) + '/' + v.slice(2);
            exp.value = v;
            document.getElementById('cv-exp').textContent = v || 'MM/YY';
        });
    }
});

// Admin product form: show the chosen photo before it is uploaded
document.addEventListener('DOMContentLoaded', () => {
    document.querySelectorAll('input[type=file][data-preview]').forEach(input => {
        const box = document.getElementById(input.dataset.preview);
        input.addEventListener('change', () => {
            const file = input.files && input.files[0];
            if (!file || !box) return;
            if (file.size > 5 * 1024 * 1024) {
                alert('The photo is larger than 5 MB. Please choose a smaller file.');
                input.value = '';
                return;
            }
            const img = document.createElement('img');
            img.alt = 'New photo';
            img.src = URL.createObjectURL(file);
            box.replaceChildren(img);
        });
    });
});
