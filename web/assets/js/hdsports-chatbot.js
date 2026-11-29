(() => {
  'use strict';
  const root = document.getElementById('hdChatbot');
  if (!root) return;
  const toggle = document.getElementById('hdChatToggle');
  const close = document.getElementById('hdChatClose');
  const panel = document.getElementById('hdChatPanel');
  const form = document.getElementById('hdChatForm');
  const input = document.getElementById('hdChatInput');
  const send = document.getElementById('hdChatSend');
  const messages = document.getElementById('hdChatMessages');
  const quick = document.getElementById('hdChatQuick');
  let busy = false;

  function openPanel(open) {
    panel.hidden = !open;
    toggle.setAttribute('aria-expanded', String(open));
    toggle.setAttribute('aria-label', open ? 'Thu gọn Trợ lý ảo HDSports' : 'Mở Trợ lý ảo HDSports');
    if (open) input.focus(); else toggle.focus();
  }
  toggle.addEventListener('click', () => openPanel(panel.hidden));
  close.addEventListener('click', () => openPanel(false));
  document.addEventListener('keydown', event => {
    if (event.key === 'Escape' && !panel.hidden) openPanel(false);
  });

  function bubble(text, fromUser) {
    const p = document.createElement('p');
    p.className = 'hd-chatbot-bubble ' + (fromUser ? 'hd-chatbot-user' : 'hd-chatbot-bot');
    p.textContent = text; // Không dùng innerHTML đối với nội dung từ người dùng/API.
    messages.appendChild(p);
    messages.scrollTop = messages.scrollHeight;
  }
  // Structured product cards; all database text is inserted via textContent.
  const money = new Intl.NumberFormat('vi-VN');
  function showProductCards(products) {
    const list = document.createElement('div');
    list.className = 'hd-chatbot-product-list';
    products.slice(0, 3).forEach(product => {
      if (!product || !Number.isSafeInteger(product.id) || product.id <= 0 ||
        !Number.isSafeInteger(product.price) || product.price < 0 ||
        typeof product.name !== 'string') return;
      const card = document.createElement('article');
      card.className = 'hd-chatbot-product-card';
      const imageBox = document.createElement('div');
      imageBox.className = 'hd-chatbot-product-icon';
      imageBox.setAttribute('aria-hidden', 'true');
      imageBox.textContent = '▣';
      // The application serves uploaded and static images under the same context path.
      // Only local, allowlisted product image paths are accepted.
      const imagePath = typeof product.imagePath === 'string' ? product.imagePath : '';
      const allowedImage = /^(?:uploads\/products\/product-[a-f0-9]{32}\.(?:jpg|png|webp)|assets\/images\/products\/[a-zA-Z0-9_-]+(?:\.[a-zA-Z0-9_-]+)*\.(?:svg|png|jpg|jpeg|webp))$/.test(imagePath);
      if (allowedImage) {
        const endpointUrl = new URL(root.dataset.chatUrl, window.location.href);
        const contextPath = endpointUrl.pathname.replace(/\/chat$/, '');
        const img = document.createElement('img');
        img.className = 'hd-chatbot-product-img';
        img.alt = '';
        img.loading = 'lazy';
        img.decoding = 'async';
        img.addEventListener('error', () => {
          img.remove();
          imageBox.textContent = '▣';
        }, { once: true });
        img.src = endpointUrl.origin + contextPath + '/' + imagePath;
        imageBox.textContent = '';
        imageBox.appendChild(img);
      }
      const body = document.createElement('div');
      body.className = 'hd-chatbot-product-body';
      const title = document.createElement('strong');
      title.className = 'hd-chatbot-product-name';
      title.textContent = product.name;
      const price = document.createElement('div');
      price.className = 'hd-chatbot-product-price';
      price.textContent = money.format(product.price) + 'đ';
      body.append(title, price);
      if (product.size || product.color) {
        const tags = document.createElement('div');
        tags.className = 'hd-chatbot-product-tags';
        [product.size && 'Size ' + product.size,
        product.color && 'Màu ' + product.color].filter(Boolean).forEach(value => {
          const tag = document.createElement('span');
          tag.textContent = value;
          tags.appendChild(tag);
        });
        body.appendChild(tags);
      }
      const bottom = document.createElement('div');
      bottom.className = 'hd-chatbot-product-bottom';
      const stock = document.createElement('span');
      stock.className = 'hd-chatbot-product-stock';
      if (product.stock === null || !Number.isSafeInteger(product.stock)) {
        stock.textContent = 'Chưa có dữ liệu tồn kho';
      } else if (product.stock <= 0) {
        stock.textContent = 'Hiện hết hàng';
      } else {
        stock.textContent = 'Còn ' + money.format(product.stock) + ' sản phẩm';
      }
      const link = document.createElement('a');
      link.className = 'hd-chatbot-product-link';
      // Build link from trusted app context + positive numeric ID, not response URL.
      const endpoint = new URL(root.dataset.chatUrl, window.location.href);
      const productUrl = new URL(endpoint.pathname.replace(/\/chat$/, '/product'), endpoint.origin);
      productUrl.searchParams.set('id', String(product.id));
      link.href = productUrl.pathname + productUrl.search;
      link.textContent = 'Xem chi tiết ›';
      bottom.append(stock, link);
      card.append(imageBox, body, bottom);
      list.appendChild(card);
    });
    if (list.childElementCount) {
      messages.appendChild(list);
      const note = document.createElement('p');
      note.className = 'hd-chatbot-product-note';
      note.textContent = 'Giá và tồn kho theo dữ liệu tại thời điểm tra cứu.';
      messages.appendChild(note);
    }
    messages.scrollTop = messages.scrollHeight;
  }
  // C5: owner-scoped order cards. No private address, email or phone displayed.
  function showOrderCards(orders) {
    const list = document.createElement('div');
    list.className = 'hd-chatbot-order-list';
    orders.slice(0, 3).forEach(order => {
      if (!order || typeof order.code !== 'string' ||
        !/^[A-Za-z0-9_-]{1,40}$/.test(order.code) ||
        !Number.isSafeInteger(order.total) || order.total < 0) return;
      const card = document.createElement('article');
      card.className = 'hd-chatbot-order-card';
      const code = document.createElement('strong');
      code.textContent = 'Đơn #' + order.code;
      const status = document.createElement('span');
      status.textContent = typeof order.status === 'string' ? order.status : 'Chưa xác định';
      const payment = document.createElement('span');
      payment.textContent = typeof order.payment === 'string' ? order.payment : '';
      const date = document.createElement('span');
      date.textContent = typeof order.date === 'string' ? order.date : '';
      const total = document.createElement('strong');
      total.textContent = money.format(order.total) + 'đ';
      const link = document.createElement('a');
      const endpoint = new URL(root.dataset.chatUrl, window.location.href);
      const ordersUrl = new URL(endpoint.pathname.replace(/\/chat$/, '/orders'), endpoint.origin);
      ordersUrl.searchParams.set('code', order.code);
      link.href = ordersUrl.pathname + ordersUrl.search;
      link.textContent = 'Xem đơn hàng ›';
      card.append(code, date, status, payment, total, link);
      list.appendChild(card);
    });
    if (list.childElementCount) messages.appendChild(list);
    messages.scrollTop = messages.scrollHeight;
  }
  function maskSensitive(message) {
    // Không lưu hoặc phản chiếu nguyên văn chuỗi giống số thẻ/mật khẩu trên giao diện.
    return message
      .replace(/(?:\d[ -]?){13,19}/g, '[thông tin nhạy cảm]')
      .replace(/(mật\s*khẩu|password|pwd|otp|cvv|cvc)\s*(?::|=|là)\s*\S+/gi, '[thông tin nhạy cảm]');
  }
  async function ask(question) {
    const raw = question.trim();
    if (!raw || busy) return;
    if (raw.length > 400) { bubble('Câu hỏi tối đa 400 ký tự.', false); return; }
    busy = true;
    send.disabled = true;
    input.disabled = true;
    bubble(maskSensitive(raw), true);
    input.value = '';
    const formData = new URLSearchParams();
    formData.set('_csrf', form.elements.namedItem('_csrf').value);
    formData.set('message', raw);
    try {
      const response = await fetch(root.dataset.chatUrl, {
        method: 'POST', credentials: 'same-origin',
        headers: {
          'Content-Type': 'application/x-www-form-urlencoded;charset=UTF-8',
          'X-Requested-With': 'XMLHttpRequest', 'Accept': 'application/json'
        },
        body: formData.toString()
      });
      const data = await response.json();
      bubble(data && typeof data.message === 'string' ? data.message : 'Không thể nhận phản hồi. Vui lòng thử lại.', false);
      if (response.ok && data && data.ok === true && Array.isArray(data.products)) {
        showProductCards(data.products);
      }
      if (response.ok && data && data.ok === true && Array.isArray(data.orders)) {
        showOrderCards(data.orders);
      }
    } catch (_) {
      bubble('Kết nối chatbot đang gián đoạn. Bạn có thể thử lại hoặc sử dụng các mục hỗ trợ trên website.', false);
    } finally {
      busy = false; send.disabled = false; input.disabled = false;
      if (!panel.hidden) input.focus();
    }
  }
  form.addEventListener('submit', e => { e.preventDefault(); ask(input.value); });
  quick.addEventListener('click', e => {
    const button = e.target.closest('button[data-question]');
    if (button) ask(button.dataset.question);
  });
})();
