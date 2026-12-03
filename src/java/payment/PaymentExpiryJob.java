package payment;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import java.util.concurrent.*;
import java.util.logging.*;

@WebListener
public class PaymentExpiryJob implements ServletContextListener {
    private static final Logger LOG = Logger.getLogger(PaymentExpiryJob.class.getName());
    private ScheduledExecutorService executor;

    @Override
    public void contextInitialized(ServletContextEvent event) {
        executor = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "hdsports-vnpay-expire");
            t.setDaemon(true);
            return t;
        });
        executor.scheduleWithFixedDelay(() -> {
            try {
                PaymentRepository.expirePending();
            } catch (Exception ex) {
                LOG.log(Level.WARNING, "Could not expire VNPAY payments", ex);
            }
        }, 60, 60, TimeUnit.SECONDS);
    }

    @Override
    public void contextDestroyed(ServletContextEvent event) {
        if (executor != null)
            executor.shutdownNow();
    }
}
