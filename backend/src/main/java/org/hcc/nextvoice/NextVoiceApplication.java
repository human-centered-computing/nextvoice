package org.hcc.nextvoice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@org.springframework.scheduling.annotation.EnableScheduling
@SpringBootApplication
public class NextVoiceApplication {
    public static void main(String[] args) { SpringApplication.run(NextVoiceApplication.class, args); }
}
