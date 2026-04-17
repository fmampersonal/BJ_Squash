package ca.hccis.squash.network

/**
 * Global configuration for the network layer.
 */
object ApiConfig {

    /**
     * The base URL for all API calls.
     *
     * Note: "10.0.2.2" is a special alias used by the Android Emulator to
     * access the 'localhost' of the host machine (your computer).
     *
     * Port 8081: The specific port where your backend service is listening.
     */
    //const val BASE_URL = "http://10.0.2.2:8081/api/SASTService/v1/"
    const val BASE_SITE = "http://hccis.ca:8080/"
    const val BASE_URL = "${BASE_SITE}api/SASTService/v1/"


}
