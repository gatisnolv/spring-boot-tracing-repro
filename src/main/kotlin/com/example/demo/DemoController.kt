package com.example.demo

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.slf4j.LoggerFactory.getLogger
import org.springframework.core.PropagationContextElement
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import reactor.core.publisher.Hooks

@RestController
@RequestMapping("/api")
class DemoController() {
    init {
        Hooks.enableAutomaticContextPropagation()
    }

    val log = getLogger(this.javaClass)

    @GetMapping
    suspend fun call(): Unit {
        log.info("No thread switch has happened yet, so no need for context propagation here")
        withContext(PropagationContextElement(currentCoroutineContext())) {
            launch {
                log.info("No dispatcher explicitly specified ${coroutineContext[CoroutineDispatcher]}")
            }
            launch(Dispatchers.IO) {
                log.info("Some other dispatcher ${coroutineContext[CoroutineDispatcher]}")
            }
        }
    }

}
