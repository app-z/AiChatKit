package com.kmp.aichatkit.network.client

class ServersConfig {

    // private val ollamaUrl = "http://localhost:11434"

    private val ollamaUrl = "http://192.168.1.215:11434"
    //    private val ollamaUrl = "http://192.168.1.216:11434"


    private val CLOUD_RU_CHAT_BASE_URL = "https://foundation-models.api.cloud.ru"

    fun getOllamaServerUrl() = ollamaUrl

    fun getCloudRuServerUrl() = CLOUD_RU_CHAT_BASE_URL

}
