(function () {
  var dialog = document.querySelector('[data-restock-dialog]');
  var form = document.querySelector('[data-restock-form]');
  if (!dialog || !form) return;

  var product = dialog.querySelector('[data-restock-product]');
  var variant = dialog.querySelector('[data-restock-variant]');
  var stock = dialog.querySelector('[data-restock-stock]');
  var quantity = dialog.querySelector('[data-restock-quantity]');

  document.addEventListener('click', function (event) {
    var openButton = event.target.closest('[data-restock-open]');
    if (openButton) {
      form.action = openButton.dataset.action;
      product.textContent = openButton.dataset.name || 'Sản phẩm';
      variant.textContent = openButton.dataset.variant || '';
      stock.textContent = openButton.dataset.stock || '0';
      quantity.value = '10';
      dialog.showModal();
      quantity.focus();
      return;
    }
    if (event.target.closest('[data-restock-close]')) dialog.close();
  });

  dialog.addEventListener('click', function (event) {
    if (event.target === dialog) dialog.close();
  });
})();
