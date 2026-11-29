"use strict";
document.addEventListener('DOMContentLoaded', () => {
  // Event delegation: sau khi mini-cart được cập nhật AJAX, ô số lượng mới vẫn hoạt động.
  const qtyTimers = new WeakMap();
  function commitQty(input) {
    const form = input.closest('form'); if (!form) return;
    const min = Number(input.min) || 1, max = Number(input.max) || 99;
    const value = Number(input.value);
    input.value = String(Number.isInteger(value) ? Math.max(min, Math.min(max, value)) : min);
    if (input.dataset.lastValue === input.value) return;
    input.dataset.lastValue = input.value;
    if (form.requestSubmit) form.requestSubmit(); else form.submit();
  }
  document.addEventListener('change', event => {
    const input = event.target.closest?.('[data-hd-auto-qty]'); if (!input) return;
    clearTimeout(qtyTimers.get(input)); qtyTimers.set(input, setTimeout(() => commitQty(input), 500));
  });
  document.addEventListener('focusout', event => {
    const input = event.target.closest?.('[data-hd-auto-qty]'); if (!input) return;
    clearTimeout(qtyTimers.get(input)); qtyTimers.set(input, setTimeout(() => commitQty(input), 500));
  });
  document.addEventListener('keydown', event => {
    const input = event.target.closest?.('[data-hd-auto-qty]'); if (input && event.key === 'Enter') {
      event.preventDefault(); clearTimeout(qtyTimers.get(input)); commitQty(input);
    }
  });
  // Chọn màu và size từ dữ liệu biến thể thật: không tự suy đoán tổ hợp màu/size.
  // Bộ đệm theo productId, nhưng mỗi lần tải lại trang đều lấy dữ liệu mới nhất.
  const variantPromises = new Map();
  function getVariants(picker) {
    const url = picker.dataset.variantsUrl;
    if (!variantPromises.has(url)) {
      variantPromises.set(url, fetch(url, { credentials: 'same-origin', cache: 'no-store' })
        .then(async r => { if (!r.ok) throw new Error('Không tải được biến thể sản phẩm'); return r.json(); })
        .catch(err => { variantPromises.delete(url); throw err; }));
    }
    return variantPromises.get(url);
  }
  const pickerContainers = root => [...root.querySelectorAll('[data-hd-variant-picker]')];
  function unique(values) { return [...new Set(values)]; }
  function setOptions(select, values, preferred, available) {
    select.replaceChildren();
    for (const value of values) {
      const item = new Option(value, value);
      item.disabled = !available(value);
      select.add(item);
    }
    if (values.includes(preferred)) select.value = preferred;
    select.disabled = values.length === 0;
  }
  // Dropdown tuỳ chỉnh: menu được gắn vào body để không bị cắt bởi mini-cart scroll.
  // Select thật vẫn là nguồn giá trị; mọi đổi màu/size dùng lại syncPicker và POST cũ.
  let openMenu = null;
  function closeVariantMenu() {
    if (!openMenu) return;
    openMenu.menu.remove();
    openMenu.button.setAttribute('aria-expanded', 'false');
    openMenu = null;
  }
  function enhancePicker(picker) {
    picker.querySelectorAll('[data-hd-color],[data-hd-size]').forEach(select => {
      if (select.dataset.hdEnhanced === '1') return;
      select.dataset.hdEnhanced = '1';
      select.classList.add('hd-native-pill-select');
      const button = document.createElement('button');
      button.type = 'button';
      button.className = 'hd-pill-trigger';
      button.setAttribute('aria-label', select.getAttribute('aria-label') || 'Chọn biến thể');
      button.setAttribute('aria-haspopup', 'listbox');
      button.setAttribute('aria-expanded', 'false');
      button.innerHTML = '<span class="hd-pill-trigger-text"></span><span class="hd-pill-chevron" aria-hidden="true"></span>';
      select.insertAdjacentElement('afterend', button);
      button.addEventListener('click', event => {
        event.preventDefault(); event.stopPropagation();
        if (select.disabled) return;
        if (openMenu?.button === button) { closeVariantMenu(); return; }
        closeVariantMenu();
        const menu = document.createElement('div');
        menu.className = 'hd-pill-popover';
        menu.setAttribute('role', 'listbox');
        menu.setAttribute('aria-label', select.getAttribute('aria-label') || 'Chọn biến thể');
        for (const option of select.options) {
          const item = document.createElement('button');
          item.type = 'button';
          item.className = 'hd-pill-option' + (option.selected ? ' is-selected' : '');
          item.textContent = option.textContent;
          item.disabled = option.disabled;
          item.setAttribute('role', 'option');
          item.setAttribute('aria-selected', option.selected ? 'true' : 'false');
          item.addEventListener('click', ev => {
            ev.preventDefault(); ev.stopPropagation();
            if (item.disabled) return;
            const newValue = option.value;
            closeVariantMenu();
            if (select.value !== newValue) {
              select.value = newValue;
              select.dispatchEvent(new Event('change', { bubbles: true }));
            }
          });
          menu.append(item);
        }
        document.body.append(menu);
        const rect = button.getBoundingClientRect();
        const width = Math.max(rect.width, 140);
        menu.style.minWidth = width + 'px';
        menu.style.maxWidth = Math.min(260, window.innerWidth - 16) + 'px';
        const height = Math.min(menu.scrollHeight, 260);
        const below = window.innerHeight - rect.bottom;
        const top = below < height + 12 && rect.top > below
          ? Math.max(8, rect.top - height - 6)
          : Math.min(window.innerHeight - height - 8, rect.bottom + 6);
        menu.style.left = Math.max(8, Math.min(rect.left, window.innerWidth - Math.max(width, 140) - 8)) + 'px';
        menu.style.top = top + 'px';
        button.setAttribute('aria-expanded', 'true');
        openMenu = { menu, button };
      });
    });
    renderPicker(picker);
  }
  function renderPicker(picker) {
    picker.querySelectorAll('[data-hd-color],[data-hd-size]').forEach(select => {
      const button = select.nextElementSibling;
      if (!button?.classList.contains('hd-pill-trigger')) return;
      const chosen = select.selectedOptions[0];
      button.querySelector('.hd-pill-trigger-text').textContent = chosen?.textContent || 'Chọn';
      button.disabled = select.disabled;
    });
  }
  document.addEventListener('click', event => {
    if (openMenu && !openMenu.menu.contains(event.target)) closeVariantMenu();
  });
  document.addEventListener('keydown', event => {
    if (event.key === 'Escape') closeVariantMenu();
  });
  window.addEventListener('resize', closeVariantMenu);
  // Popup gắn theo tọa độ khung nhìn; đóng khi cuộn để không trôi khỏi ô chọn.
  window.addEventListener('scroll', event => {
    if (openMenu && !openMenu.menu.contains(event.target)) closeVariantMenu();
  }, true);
  function syncPicker(picker, changed) {
    const variants = picker._variants || [];
    const colors = picker.querySelector('[data-hd-color]');
    const sizes = picker.querySelector('[data-hd-size]');
    let color = colors.value || picker.dataset.currentColor;
    let size = sizes.value || picker.dataset.currentSize;
    const valid = variants.filter(v => v.stock > 0);
    if (!valid.length) {
      const target = picker.querySelector('[data-hd-target-variant]');
      if (target) target.value = '';
      const buy = picker.closest('form[data-hd-ajax-add]')?.querySelector('[data-hd-add-button]');
      if (buy) buy.disabled = true;
      renderPicker(picker);
      return;
    }
    // Khi màu/size không tồn tại cùng nhau, ưu tiên lựa chọn vừa được người dùng đổi.
    let chosen = valid.find(v => v.color === color && v.size === size);
    if (!chosen) chosen = changed === 'size'
      ? valid.find(v => v.size === size)
      : valid.find(v => v.color === color);
    if (!chosen) chosen = valid[0];
    color = chosen.color; size = chosen.size;
    setOptions(colors, unique(variants.map(v => v.color)), color,
      v => valid.some(item => item.color === v));
    setOptions(sizes, unique(variants.filter(v => v.color === color).map(v => v.size)), size,
      v => valid.some(item => item.color === color && item.size === v));
    // Nếu màu hiện tại chỉ có một số size, hiển thị đúng các size của màu này.
    const selected = valid.find(v => v.color === colors.value && v.size === sizes.value) || chosen;
    const target = picker.querySelector('[data-hd-target-variant]');
    if (target) target.value = String(selected.id);
    const enclosing = picker.closest('.hd-detail-buy, .hd-mini-line, .hd-cart-line');
    const qty = enclosing?.querySelector('[name="quantity"]');
    if (qty) {
      qty.max = String(Math.min(99, selected.stock));
      if (Number(qty.value) > Number(qty.max)) qty.value = qty.max;
      syncStepper(qty.closest('[data-hd-stepper]'));
    }
    const note = picker.querySelector('[data-hd-stock-note]');
    if (note) note.textContent = 'Còn hàng: ' + selected.stock;
    const buy = enclosing?.querySelector('[data-hd-add-button]');
    if (buy) buy.disabled = false;
    renderPicker(picker);
    return selected;
  }
  async function initPicker(picker) {
    if (picker.dataset.ready === '1' || picker.dataset.loading === '1') return;
    picker.dataset.loading = '1';
    const color = picker.querySelector('[data-hd-color]');
    const size = picker.querySelector('[data-hd-size]');
    enhancePicker(picker);
    color.disabled = true; size.disabled = true;
    renderPicker(picker);
    try {
      const variants = await getVariants(picker);
      if (!picker.isConnected) return;
      picker._variants = Array.isArray(variants) ? variants : [];
      const current = picker._variants.find(v => String(v.id) === picker.dataset.currentId);
      if (current) {
        picker.dataset.currentColor = current.color;
        picker.dataset.currentSize = current.size;
      }
      // Chọn mặc định tổ hợp đang có sẵn tồn kho ở trang sản phẩm.
      const fallback = current || picker._variants.find(v => v.stock > 0);
      color.replaceChildren(new Option(fallback?.color || 'Hết hàng', fallback?.color || ''));
      size.replaceChildren(new Option(fallback?.size || 'Hết hàng', fallback?.size || ''));
      syncPicker(picker, 'init');
      picker.dataset.ready = '1';
    } catch (err) {
      if (picker.isConnected) notice(err.message || 'Không tải được biến thể');
    } finally { picker.dataset.loading = '0'; renderPicker(picker); }
  }
  function initAllPickers(root = document) {
    pickerContainers(root).forEach(el => { initPicker(el); });
  }
  initAllPickers();
  document.addEventListener('change', event => {
    const select = event.target.closest?.('[data-hd-color],[data-hd-size]');
    if (!select) return;
    const picker = select.closest('[data-hd-variant-picker]');
    if (!picker || picker.dataset.ready !== '1') return;
    const selected = syncPicker(picker, select.matches('[data-hd-size]') ? 'size' : 'color');
    const form = picker.querySelector('.hd-variant-change-form');
    if (form && selected && String(selected.id) !== picker.dataset.currentId) {
      // Server xác minh id biến thể, id sản phẩm và số lượng khi nhận POST.
      if (form.requestSubmit) form.requestSubmit(); else form.submit();
    }
  });
  // Stepper có chặn biên 1..min(stock,99), cả khi giỏ cập nhật bằng AJAX.
  function syncStepper(stepper) {
    if (!stepper) return;
    const input = stepper.querySelector('input[name="quantity"]');
    if (!input) return;
    const min = Number(input.min) || 1, max = Number(input.max) || 99;
    const number = Number(input.value);
    stepper.querySelector('[data-hd-step="-1"]').disabled = number <= min;
    stepper.querySelector('[data-hd-step="1"]').disabled = number >= max || max < min;
  }
  document.querySelectorAll('[data-hd-stepper]').forEach(syncStepper);
  // SỬA: Mini-cart dùng AJAX trực tiếp, không phụ thuộc requestSubmit/form submit.
  // Lắng nghe capture để chặn Bootstrap dropdown bắt click +/- và đóng mini-cart.
  let miniQtyBusy = false;
  document.addEventListener('click', async event => {
    const button = event.target.closest?.('.hd-mini-cart [data-hd-step]');
    if (!button) return;
    event.preventDefault(); event.stopPropagation();
    if (miniQtyBusy || button.disabled) return;
    const stepper = button.closest('[data-hd-stepper]');
    const input = stepper?.querySelector('input[name="quantity"]');
    const form = input?.closest('form[data-hd-mini-action]');
    if (!input || !form) return;
    const current = Number(input.value), next = current + Number(button.dataset.hdStep);
    const min = Number(input.min) || 1, max = Number(input.max) || 99;
    if (!Number.isInteger(next) || next < min || next > max) return;
    miniQtyBusy = true;
    input.value = String(next);
    syncStepper(stepper);
    try {
      const data = await postCart(form);
      if (!data) return;
      document.querySelectorAll('[data-hd-cart-badge]').forEach(el => el.textContent = data.count);
      closeVariantMenu();
      await refreshMiniCart();
    } catch (err) {
      input.value = String(current);
      syncStepper(stepper);
      notice(err.message || 'Không cập nhật được số lượng');
    } finally {
      miniQtyBusy = false;
    }
  }, true);
  document.addEventListener('click', event => {
    const button = event.target.closest?.('[data-hd-step]');
    if (!button) return;
    const stepper = button.closest('[data-hd-stepper]');
    const input = stepper?.querySelector('input[name="quantity"]');
    if (!input) return;
    const next = Number(input.value) + Number(button.dataset.hdStep);
    const min = Number(input.min) || 1, max = Number(input.max) || 99;
    if (next < min || next > max) return;
    input.value = String(next);
    syncStepper(stepper);
    if (input.closest('.hd-detail-buy')) return; // Chỉ chọn số lượng, chưa thêm vào giỏ.
    const form = input.closest('form');
    if (form?.requestSubmit) form.requestSubmit(); else form?.submit();
  });
  document.querySelectorAll('.hd-cart-parent').forEach(parent => {
    parent.addEventListener('click', event => { if (event.target.closest('.hd-mini-cart')) event.stopPropagation(); });
  });

  // Tất cả thao tác AJAX giỏ hàng sử dụng phản hồi JSON, không đưa HTML lỗi lên UI.
  function notice(message) {
    document.querySelector('.hd-quick-message')?.remove();
    const box = document.createElement('div'); box.className = 'hd-quick-message'; box.setAttribute('role', 'alert');
    box.textContent = message; document.body.append(box); box.addEventListener('click', () => box.remove());
  }
  async function postCart(form) {
    const response = await fetch(form.getAttribute('action'), {
      method: 'POST', body: new URLSearchParams(new FormData(form)), credentials: 'same-origin',
      headers: { 'X-Requested-With': 'XMLHttpRequest', 'Accept': 'application/json' }
    });
    const contentType = response.headers.get('content-type') || '';
    if (response.status === 401) {
      const where = location.pathname + location.search;
      const contextPath = new URL(form.getAttribute('action'), location.href).pathname.replace(/\/cart$/, '');
      location.assign(contextPath + '/login?returnUrl=' + encodeURIComponent(where));
      return null;
    }
    if (!contentType.includes('application/json')) {
      throw new Error('Server không trả JSON (' + response.status + '). Kiểm tra CSRF và Output Tomcat.');
    }
    const data = await response.json();
    if (!response.ok || !data.ok) throw new Error(data.message || 'Không cập nhật được giỏ hàng');
    return data;
  }
  async function refreshMiniCart() {
    const current = document.querySelector('.hd-cart-parent .hd-mini-cart');
    const trigger = document.querySelector('#hdCartTrigger');
    if (!current || !trigger) return false;
    const url = (trigger.getAttribute('href') || '/HDSports/cart').replace(/\/cart(?:\?.*)?$/, '/cart/mini');
    const response = await fetch(url, { credentials: 'same-origin', headers: { 'X-Requested-With': 'XMLHttpRequest' } });
    if (!response.ok) throw new Error('Không tải được mini-cart (HTTP ' + response.status + ')');
    const html = await response.text();
    const doc = new DOMParser().parseFromString(html, 'text/html');
    const latest = doc.querySelector('.hd-mini-cart');
    if (!latest) throw new Error('Thiếu nội dung mini-cart từ server');
    closeVariantMenu();
    current.innerHTML = latest.innerHTML;
    current.dataset.cartCount = latest.dataset.cartCount;
    document.querySelectorAll('[data-hd-cart-badge]').forEach(el => el.textContent = latest.dataset.cartCount || '0');
    current.querySelectorAll('[data-hd-auto-qty]').forEach(el => el.dataset.lastValue = el.value);
    current.querySelectorAll('[data-hd-stepper]').forEach(syncStepper);
    initAllPickers(current);
    window.bootstrap?.Dropdown?.getOrCreateInstance(trigger).show();
    return true;
  }
  document.addEventListener('submit', async event => {
    const form = event.target.closest?.('[data-hd-quick-add], [data-hd-ajax-add], [data-hd-mini-action]');
    if (!form) return;
    event.preventDefault();
    if (form.dataset.hdBusy === '1') return;
    form.dataset.hdBusy = '1';
    const button = form.querySelector('button[type="submit"]');
    if (button?.disabled) { form.dataset.hdBusy = '0'; return; }
    if (button) button.disabled = true;
    form.querySelectorAll('[data-hd-step]').forEach(b => b.disabled = true);
    try {
      const data = await postCart(form);
      if (!data) return;
      document.querySelectorAll('[data-hd-cart-badge]').forEach(el => el.textContent = data.count);
      const hasMini = await refreshMiniCart();
      if (!hasMini && location.pathname.endsWith('/cart')) location.reload();
      else if (!hasMini) notice('Đã thêm sản phẩm. Mở biểu tượng giỏ để xem.');
    } catch (err) { notice(err.message || 'Có lỗi cập nhật giỏ hàng'); }
    finally {
      form.dataset.hdBusy = '0';
      if (button) button.disabled = false;
      form.querySelectorAll('[data-hd-stepper]').forEach(syncStepper);
    }
  });

  const province = document.querySelector('#hdProvince'), district = document.querySelector('#hdDistrict'), ward = document.querySelector('#hdWard');
  if (province && district && ward && window.HD_PROVINCES) {
    const fill = (select, entries, caption) => { select.replaceChildren(new Option(caption, '')); for (const name of entries) select.add(new Option(name, name)); };
    fill(province, Object.keys(window.HD_PROVINCES), 'Chọn tỉnh/thành');
    province.addEventListener('change', () => { fill(district, Object.keys(window.HD_PROVINCES[province.value] || {}), 'Chọn quận/huyện'); fill(ward, [], 'Chọn phường/xã'); });
    district.addEventListener('change', () => fill(ward, (window.HD_PROVINCES[province.value] || {})[district.value] || [], 'Chọn phường/xã'));
  }
  document.querySelectorAll('input[name="paymentMethod"]').forEach(radio => radio.addEventListener('change', () => {
    const note = document.querySelector('#hdBankNotice'); if (note) note.hidden = document.querySelector('input[name="paymentMethod"]:checked')?.value !== 'bank';
  }));
});
