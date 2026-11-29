// Chỉ xử lý xem trước ảnh và lọc loại theo bộ môn; kiểm tra cuối cùng ở server.
(() => {
    const category = document.getElementById('categoryId');
    const type = document.getElementById('typeId');
    if (category && type) {
        const update = () => {
            for (const option of type.options) {
                if (!option.dataset.category) continue;
                option.hidden = option.dataset.category !== category.value;
                option.disabled = option.hidden;
                if (option.hidden && option.selected) type.value = '';
            }
        };
        category.addEventListener('change', update);
        update();
    }
    const input = document.getElementById('productImage');
    const preview = document.getElementById('imagePreview');
    if (input && preview) {
        let objectUrl = null;
        input.addEventListener('change', () => {
            const file = input.files[0];
            if (!file) return;
            if (!['image/jpeg', 'image/png', 'image/webp'].includes(file.type) || file.size > 3 * 1024 * 1024) {
                alert('Chỉ chọn JPG, PNG, WebP tối đa 3 MB');
                input.value = '';
                return;
            }
            if (objectUrl) URL.revokeObjectURL(objectUrl);
            objectUrl = URL.createObjectURL(file);
            preview.src = objectUrl;
            preview.style.display = '';
        });
    }
})();
