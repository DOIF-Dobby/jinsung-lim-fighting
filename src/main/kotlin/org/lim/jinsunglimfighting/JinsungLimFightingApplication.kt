package org.lim.jinsunglimfighting

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.data.jpa.repository.config.EnableJpaAuditing
import org.springframework.scheduling.annotation.EnableAsync

@EnableAsync
@EnableJpaAuditing
@SpringBootApplication
class JinsungLimFightingApplication

fun main(args: Array<String>) {
    runApplication<JinsungLimFightingApplication>(*args)
}
