package com.example.planmy.data.network

import io.ktor.client.HttpClient
import io.ktor.client.engine.darwin.Darwin

/** JSON (de)serialization and redacted logging are done by [PlanMyApi] itself. */
actual fun platformHttpClient(): HttpClient = HttpClient(Darwin)
