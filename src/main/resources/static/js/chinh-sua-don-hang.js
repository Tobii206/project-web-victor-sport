(function () {
  function updateProductPicker(dialog, resetVariant) {
    var product = dialog.querySelector('[data-dialog-product-select]');
    var variant = dialog.querySelector('[data-dialog-variant-select]');
    var quantity = dialog.querySelector('[data-dialog-quantity]');
    var image = dialog.querySelector('[data-dialog-product-image]');
    var name = dialog.querySelector('[data-dialog-product-name]');
    var variantName = dialog.querySelector('[data-dialog-variant-name]');
    if (!product || !variant || !quantity || !image || !name || !variantName) return;

    var selectedId = resetVariant ? '' : variant.value;
    var selectedAvailable = false;
    Array.prototype.forEach.call(variant.options, function (option) {
      if (!option.dataset.productId) return;
      var belongsToProduct = option.dataset.productId === product.value;
      option.hidden = !belongsToProduct;
      option.disabled = Number(option.dataset.stock || 0) < 1;
      if (option.value === selectedId && belongsToProduct && !option.disabled) selectedAvailable = true;
    });

    var placeholder = variant.options[0];
    if (placeholder && !placeholder.dataset.productId) {
      placeholder.hidden = false;
      placeholder.textContent = product.value ? 'Chọn màu và size' : 'Chọn sản phẩm trước';
    }

    if (!selectedAvailable) {
      var firstAvailable = Array.prototype.find.call(variant.options, function (option) {
        return option.dataset.productId === product.value && !option.disabled;
      });
      variant.value = firstAvailable ? firstAvailable.value : '';
    } else {
      variant.value = selectedId;
    }

    var productOption = product.options[product.selectedIndex];
    var variantOption = variant.options[variant.selectedIndex];
    var hasProduct = Boolean(product.value);
    image.src = (variantOption && variantOption.dataset.image)
      || (productOption && productOption.dataset.image)
      || '/images/giay-mac-dinh.svg';
    image.alt = hasProduct ? 'Ảnh ' + productOption.textContent.trim() : 'Ảnh xem trước sản phẩm';
    name.textContent = hasProduct ? productOption.textContent.trim() : 'Chọn sản phẩm để xem ảnh';
    variantName.textContent = variantOption && variantOption.dataset.productId
      ? variantOption.textContent.trim()
      : 'Ảnh sản phẩm sẽ hiện ở đây';
    var stock = variantOption && variantOption.dataset.productId
      ? Number(variantOption.dataset.stock || 0) : 0;
    quantity.max = stock > 0 ? String(stock) : '1';
    if (stock > 0 && Number(quantity.value) > stock) quantity.value = String(stock);
  }

  function appendSelectedProduct(dialog) {
    var product = dialog.querySelector('[data-dialog-product-select]');
    var variant = dialog.querySelector('[data-dialog-variant-select]');
    var quantity = dialog.querySelector('[data-dialog-quantity]');
    if (!product || !variant || !quantity) return;
    if (!product.reportValidity() || !variant.reportValidity() || !quantity.reportValidity()) return;

    var variantOption = variant.options[variant.selectedIndex];
    var amount = Number(quantity.value);
    var stock = Number(variantOption && variantOption.dataset.stock || 0);
    if (!variantOption || !variantOption.dataset.productId || amount < 1 || amount > stock) {
      quantity.setCustomValidity('Số lượng vượt quá tồn kho của phiên bản đã chọn.');
      quantity.reportValidity();
      quantity.setCustomValidity('');
      return;
    }

    var section = dialog.closest('.order-edit-products');
    var form = section && section.querySelector('[data-edit-order-lines]');
    var rows = form && form.querySelector('[data-edit-order-rows]');
    var template = form && form.querySelector('template[data-new-order-row]');
    if (!rows || !template || !template.content.firstElementChild) return;

    var row = template.content.firstElementChild.cloneNode(true);
    var rowProduct = row.querySelector('[data-product-select]');
    var rowVariant = row.querySelector('[data-variant-select]');
    rowProduct.value = product.value;
    rowVariant.value = variant.value;
    rowVariant.dataset.stock = String(stock);
    row.querySelector('[name="soLuong"]').value = String(amount);

    Array.prototype.forEach.call(rowVariant.options, function (option) {
      if (!option.dataset.productId) return;
      option.hidden = option.dataset.productId !== rowProduct.value;
      option.disabled = Number(option.dataset.stock || 0) < 1;
    });

    var image = row.querySelector('[data-product-image]');
    var productOption = rowProduct.options[rowProduct.selectedIndex];
    image.src = variantOption.dataset.image || productOption.dataset.image || '/images/giay-mac-dinh.svg';
    image.alt = 'Ảnh ' + productOption.textContent.trim();
    rows.appendChild(row);
    rows.querySelectorAll('.order-edit-index').forEach(function (index, position) {
      index.textContent = String(position + 1).padStart(2, '0');
    });
    dialog.close();
  }

  document.addEventListener('click', function (event) {
    var closeButton = event.target.closest('[data-close-order-dialog]');
    if (closeButton) {
      event.preventDefault();
      var closeDialog = closeButton.closest('dialog[data-order-product-dialog]');
      if (closeDialog && closeDialog.open) closeDialog.close();
      return;
    }

    var confirmButton = event.target.closest('[data-confirm-add-product]');
    if (confirmButton) {
      event.preventDefault();
      var confirmDialog = confirmButton.closest('dialog[data-order-product-dialog]');
      if (confirmDialog) appendSelectedProduct(confirmDialog);
      return;
    }

    var addButton = event.target.closest('[data-add-order-row]');
    if (!addButton) return;

    event.preventDefault();
    var section = addButton.closest('.order-edit-products');
    var dialog = section && section.querySelector('[data-order-product-dialog]');
    if (!dialog || dialog.open) return;

    var product = dialog.querySelector('[data-dialog-product-select]');
    var variant = dialog.querySelector('[data-dialog-variant-select]');
    var quantity = dialog.querySelector('[data-dialog-quantity]');
    if (product && variant && quantity) {
      product.value = '';
      variant.selectedIndex = 0;
      quantity.value = '1';
      updateProductPicker(dialog, true);
    }

    if (typeof dialog.showModal === 'function') dialog.showModal();
    else dialog.setAttribute('open', '');
  });

  document.addEventListener('change', function (event) {
    var field = event.target;
    if (!field.matches('[data-dialog-product-select], [data-dialog-variant-select]')) return;
    var dialog = field.closest('[data-order-product-dialog]');
    if (dialog) updateProductPicker(dialog, field.matches('[data-dialog-product-select]'));
  });

  function initializeForm(form) {
    if (form.dataset.orderEditorReady === 'true') return;

    var rows = form.querySelector('[data-edit-order-rows]');
    var template = form.querySelector('template[data-new-order-row]');
    var section = form.closest('.order-edit-products');
    var dialog = section && section.querySelector('[data-order-product-dialog]');
    if (!rows || !template || !template.content.firstElementChild) return;
    if (!dialog) return;
    form.dataset.orderEditorReady = 'true';

    var pickerProduct = dialog.querySelector('[data-dialog-product-select]');
    var pickerVariant = dialog.querySelector('[data-dialog-variant-select]');
    var pickerQuantity = dialog.querySelector('[data-dialog-quantity]');
    var pickerImage = dialog.querySelector('[data-dialog-product-image]');
    var pickerName = dialog.querySelector('[data-dialog-product-name]');
    var pickerVariantName = dialog.querySelector('[data-dialog-variant-name]');
    var templateRow = template.content.firstElementChild;
    pickerProduct.innerHTML = templateRow.querySelector('[data-product-select]').innerHTML;
    pickerVariant.innerHTML = templateRow.querySelector('[data-variant-select]').innerHTML;

    dialog.addEventListener('beforetoggle', function (event) {
      if (event.newState === 'open') resetPicker();
    });

    function updateIndexes() {
      rows.querySelectorAll('[data-edit-order-row] .order-edit-index').forEach(function (index, position) {
        index.textContent = String(position + 1).padStart(2, '0');
      });
    }

    function updateRow(row, chooseFirstVariant) {
      var product = row.querySelector('[data-product-select]');
      var variant = row.querySelector('[data-variant-select]');
      var image = row.querySelector('[data-product-image]');
      var currentId = row.dataset.currentVariant;
      var selectedId = chooseFirstVariant ? '' : variant.value;
      var selectedStillVisible = false;

      Array.prototype.forEach.call(variant.options, function (option) {
        if (!option.dataset.productId) return;
        var belongsToProduct = option.dataset.productId === product.value;
        option.hidden = !belongsToProduct;
        option.disabled = Number(option.dataset.stock || 0) < 1 && option.value !== currentId;
        if (option.value === selectedId && belongsToProduct && !option.disabled) selectedStillVisible = true;
      });

      var placeholder = variant.options[0];
      if (placeholder && !placeholder.dataset.productId) {
        placeholder.hidden = false;
        placeholder.textContent = product.value ? 'Chọn màu và size' : 'Chọn sản phẩm trước';
      }

      if (!selectedStillVisible) {
        var firstAvailable = Array.prototype.find.call(variant.options, function (option) {
          return option.dataset.productId === product.value && !option.disabled;
        });
        variant.value = firstAvailable ? firstAvailable.value : '';
      } else {
        variant.value = selectedId;
      }

      var selectedVariant = variant.options[variant.selectedIndex];
      var selectedProduct = product.options[product.selectedIndex];
      var imageUrl = selectedVariant && selectedVariant.dataset.image
        || selectedProduct && selectedProduct.dataset.image
        || '/images/giay-mac-dinh.svg';
      image.src = imageUrl;
      image.alt = selectedProduct && selectedProduct.textContent.trim()
        ? 'Ảnh ' + selectedProduct.textContent.trim()
        : 'Ảnh sản phẩm';
    }

    function updatePicker(chooseFirstVariant) {
      var selectedId = chooseFirstVariant ? '' : pickerVariant.value;
      var selectedStillVisible = false;
      Array.prototype.forEach.call(pickerVariant.options, function (option) {
        if (!option.dataset.productId) return;
        var belongsToProduct = option.dataset.productId === pickerProduct.value;
        option.hidden = !belongsToProduct;
        option.disabled = Number(option.dataset.stock || 0) < 1;
        if (option.value === selectedId && belongsToProduct && !option.disabled) selectedStillVisible = true;
      });

      var placeholder = pickerVariant.options[0];
      if (placeholder && !placeholder.dataset.productId) {
        placeholder.hidden = false;
        placeholder.textContent = pickerProduct.value ? 'Chọn màu và size' : 'Chọn sản phẩm trước';
      }

      if (!selectedStillVisible) {
        var firstAvailable = Array.prototype.find.call(pickerVariant.options, function (option) {
          return option.dataset.productId === pickerProduct.value && !option.disabled;
        });
        pickerVariant.value = firstAvailable ? firstAvailable.value : '';
      } else {
        pickerVariant.value = selectedId;
      }

      var productOption = pickerProduct.options[pickerProduct.selectedIndex];
      var variantOption = pickerVariant.options[pickerVariant.selectedIndex];
      var hasProduct = Boolean(pickerProduct.value);
      pickerImage.src = (variantOption && variantOption.dataset.image)
        || (productOption && productOption.dataset.image)
        || '/images/giay-mac-dinh.svg';
      pickerImage.alt = hasProduct ? 'Ảnh ' + productOption.textContent.trim() : 'Ảnh xem trước sản phẩm';
      pickerName.textContent = hasProduct ? productOption.textContent.trim() : 'Chọn sản phẩm để xem ảnh';
      pickerVariantName.textContent = variantOption && variantOption.dataset.productId
        ? variantOption.textContent.trim()
        : 'Ảnh sản phẩm sẽ hiện ở đây';
      var available = variantOption && variantOption.dataset.productId
        ? Number(variantOption.dataset.stock || 0) : 0;
      pickerQuantity.max = available > 0 ? String(available) : '1';
      if (Number(pickerQuantity.value) > available && available > 0) pickerQuantity.value = String(available);
    }

    function resetPicker() {
      pickerProduct.value = '';
      pickerVariant.selectedIndex = 0;
      pickerQuantity.value = '1';
      updatePicker(true);
    }

    form.addEventListener('click', function (event) {
      var remove = event.target.closest('[data-remove-order-row]');
      if (!remove) return;
      var row = remove.closest('[data-edit-order-row]');
      var lineId = row.querySelector('[name="idDong"]').value;
      var quantity = row.querySelector('[name="soLuong"]');
      if (lineId === '0') {
        row.remove();
        updateIndexes();
        return;
      }

      if (row.classList.contains('is-removed')) {
        quantity.value = row.dataset.previousQuantity || '1';
        row.classList.remove('is-removed');
        remove.querySelector('.order-edit-remove-label').textContent = 'Bỏ sản phẩm';
        remove.setAttribute('aria-label', 'Bỏ sản phẩm khỏi đơn');
      } else {
        row.dataset.previousQuantity = quantity.value;
        quantity.value = '0';
        row.classList.add('is-removed');
        remove.querySelector('.order-edit-remove-label').textContent = 'Hoàn tác';
        remove.setAttribute('aria-label', 'Khôi phục sản phẩm trong đơn');
      }
    });

    pickerProduct.addEventListener('change', function () { updatePicker(true); });
    pickerVariant.addEventListener('change', function () { updatePicker(false); });

    dialog.addEventListener('close', resetPicker);

    form.addEventListener('change', function (event) {
      if (event.target.matches('[data-product-select]')) {
        updateRow(event.target.closest('[data-edit-order-row]'), true);
      } else if (event.target.matches('[data-variant-select]')) {
        updateRow(event.target.closest('[data-edit-order-row]'), false);
      }
    });

    form.addEventListener('submit', function (event) {
      if (!window.confirm('Lưu thay đổi sản phẩm? Tổng tiền và mã thanh toán đang chờ sẽ được cập nhật.')) {
        event.preventDefault();
      }
    });

    updateIndexes();
    rows.querySelectorAll('[data-edit-order-row]').forEach(function (row) {
      updateRow(row, false);
    });
  }

  function initialize() {
    document.querySelectorAll('[data-edit-order-lines]').forEach(initializeForm);
  }

  if (document.readyState === 'loading') {
    document.addEventListener('DOMContentLoaded', initialize, { once: true });
  } else {
    initialize();
  }
})();
