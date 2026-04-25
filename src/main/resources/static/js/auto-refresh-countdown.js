/**
 * Shared countdown auto-refresh for admin/staff pages (orders, tables, kitchen, waiter, table detail).
 */
(function () {
    // Updated refresh interval to 30 seconds
    const refreshIntervalMs = 30000;
    const tickMs = 1000;

    let intervalId = null;
    let visibilityHandler = null;

    function clearRefreshInterval() {
        if (intervalId !== null) {
            clearInterval(intervalId);
            intervalId = null;
        }
        window._lumiereAutoRefreshTimer = null;
    }

    function detachVisibilityListener() {
        if (visibilityHandler) {
            document.removeEventListener('visibilitychange', visibilityHandler);
            visibilityHandler = null;
        }
    }

    window.LumiereAutoRefresh = {
        start: function (options) {
            options = options || {};

            clearRefreshInterval();
            detachVisibilityListener();

            const refreshIntervalSec = refreshIntervalMs / tickMs;
            let count = refreshIntervalSec;
            const cd = document.getElementById('countdown');
            const icon = document.getElementById('refreshIcon');

            function runTick() {
                count--;
                if (cd) {
                    cd.textContent = count;
                }
                if (count <= 3 && icon) {
                    icon.style.animation = 'spin .6s linear infinite';
                }
                if (count <= 0) {
                    clearRefreshInterval();
                    detachVisibilityListener();
                    if (typeof options.beforeReload === 'function') {
                        try {
                            options.beforeReload();
                        } catch (e) {
                            console.error("beforeReload error:", e);
                        }
                    }
                    console.log("Triggering auto-refresh...");
                    window.location.reload();
                }
            }

            function beginInterval() {
                clearRefreshInterval();
                intervalId = setInterval(function () {
                    runTick();
                }, tickMs);
                window._lumiereAutoRefreshTimer = intervalId;
            }

            visibilityHandler = function () {
                if (document.hidden) {
                    clearRefreshInterval();
                } else if (count > 0) {
                    beginInterval();
                }
            };

            document.addEventListener('visibilitychange', visibilityHandler);

            if (!document.hidden) {
                beginInterval();
            }

            console.log("Auto-refresh every 30 seconds initialized");
        },
        manualReload: function (options) {
            options = options || {};
            clearRefreshInterval();
            detachVisibilityListener();
            if (typeof options.beforeReload === 'function') {
                try {
                    options.beforeReload();
                } catch (e) {
                    console.error("beforeReload error:", e);
                }
            }
            window.location.reload();
        }
    };
})();
