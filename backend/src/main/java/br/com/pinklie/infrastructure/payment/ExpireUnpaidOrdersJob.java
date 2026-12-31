package br.com.pinklie.infrastructure.payment;

import br.com.pinklie.application.usecase.ExpireUnpaidOrdersUseCase;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ExpireUnpaidOrdersJob {

    private final ExpireUnpaidOrdersUseCase expireUnpaidOrdersUseCase;

    public ExpireUnpaidOrdersJob(ExpireUnpaidOrdersUseCase expireUnpaidOrdersUseCase) {
        this.expireUnpaidOrdersUseCase = expireUnpaidOrdersUseCase;
    }

    @Scheduled(fixedDelay = 60000)
    public void run() {
        expireUnpaidOrdersUseCase.execute();
    }
}
