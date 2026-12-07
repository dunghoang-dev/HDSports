
/* HDSports - Responsive Admin Tables */
(function () {
    "use strict";

    function setupMobileTables() {
        const tables = document.querySelectorAll(
            ".hd-admin-main .table-responsive > table"
        );

        tables.forEach(function (table) {
            const headers = Array.from(
                table.querySelectorAll("thead th")
            ).map(function (th) {
                return th.textContent.trim();
            });

            if (headers.length === 0) return;

            table.classList.add("hd-mobile-card-table");

            const wrapper = table.closest(".table-responsive");
            if (wrapper) {
                wrapper.classList.add("hd-mobile-card-wrap");
            }

            table.querySelectorAll("tbody tr").forEach(function (tr) {
                const cells = Array.from(tr.children).filter(
                    function (cell) {
                        return cell.tagName === "TD";
                    }
                );

                cells.forEach(function (td, index) {
                    if (td.hasAttribute("colspan")) return;

                    let label = headers[index] || "";

                    if (!label && index === cells.length - 1) {
                        label = "Thao tác";
                    }

                    td.setAttribute("data-mobile-label", label);
                });
            });
        });
    }

    if (document.readyState === "loading") {
        document.addEventListener(
            "DOMContentLoaded",
            setupMobileTables
        );
    } else {
        setupMobileTables();
    }
})();
