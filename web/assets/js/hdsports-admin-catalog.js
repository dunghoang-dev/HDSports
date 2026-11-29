// SỬA A4+: chỉ xem trước ảnh trên trình duyệt, server kiểm tra lại khi upload.
(() => {
  const file = document.getElementById('catalogImageFile');
  const preview = document.getElementById('catalogImagePreview');
  if (!file || !preview) return;
  let objectUrl = null;
  file.addEventListener('change', () => {
    if (objectUrl) URL.revokeObjectURL(objectUrl);
    const image = file.files && file.files[0];
    if (!image) return;
    if (!['image/jpeg', 'image/png', 'image/webp'].includes(image.type) || image.size > 3 * 1024 * 1024) {
      file.value = ''; alert('Chỉ chấp nhận JPG, PNG, WebP tối đa 3 MB'); return;
    }
    objectUrl = URL.createObjectURL(image);
    preview.src = objectUrl;
    preview.classList.remove('d-none');
  });
  window.addEventListener('pagehide', () => { if (objectUrl) URL.revokeObjectURL(objectUrl); });
})();
