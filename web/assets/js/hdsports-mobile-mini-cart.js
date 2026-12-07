
/*
 * HDSports - Mini Cart Responsive
 * Tái sử dụng Mini-cart desktop trên mobile.
 */

(function () {
    "use strict";

    function initMobileMiniCart() {

        const cart = document.querySelector(
            ".hd-header-actions .hd-cart-parent"
        );

        const mobileSlot = document.querySelector(
            ".hd-mobile-cart-slot"
        );

        if (!cart || !mobileSlot) return;

        const originalParent = cart.parentElement;
        const originalNext = cart.nextSibling;

        const fallback = mobileSlot.querySelector(
            ".hd-mobile-cart"
        );

        const mobileQuery = window.matchMedia(
            "(max-width: 991.98px)"
        );

        function syncCartPosition() {

            // Đóng dropdown trước khi chuyển vị trí.
            const trigger = cart.querySelector(
                "#hdCartTrigger"
            );

            const instance =
                window.bootstrap?.Dropdown?.getInstance(trigger);

            if (instance) {
                instance.hide();
            }

            if (mobileQuery.matches) {

                // Di chuyển Mini-cart sang navbar điện thoại.
                mobileSlot.appendChild(cart);

                if (fallback) {
                    fallback.hidden = true;
                }

                cart.classList.add(
                    "hd-mobile-cart-active"
                );

            } else {

                // Trả Mini-cart về navbar laptop.
                if (originalNext &&
                    originalNext.parentNode === originalParent) {

                    originalParent.insertBefore(
                        cart,
                        originalNext
                    );

                } else {

                    originalParent.appendChild(cart);

                }

                if (fallback) {
                    fallback.hidden = false;
                }

                cart.classList.remove(
                    "hd-mobile-cart-active"
                );
            }
        }

        // Khởi tạo lần đầu.
        syncCartPosition();

        // Cập nhật khi đổi kích thước màn hình.
        if (mobileQuery.addEventListener) {
            mobileQuery.addEventListener(
                "change",
                syncCartPosition
            );
        } else {
            mobileQuery.addListener(
                syncCartPosition
            );
        }
    }

    if (document.readyState === "loading") {

        document.addEventListener(
            "DOMContentLoaded",
            initMobileMiniCart
        );

    } else {

        initMobileMiniCart();

    }

})();
