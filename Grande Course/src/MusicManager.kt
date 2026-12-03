
package racing

import javazoom.jl.player.Player

object MusicManager {

    @Volatile
    private var isPlaying = false

    @Volatile
    private var currentPlayer: Player? = null

    private var musicThread: Thread? = null

    @Synchronized
    fun startPlaylist() {
        if (isPlaying) {
            println("Музыка уже запущена")
            return
        }

        isPlaying = true
        println("Запускаем музыкальный плейлист")

        musicThread = Thread {
            println("ПОТОК МУЗЫКИ ЗАПУЩЕН")

            val classLoader = MusicManager::class.java.classLoader

            while (isPlaying) {
                for (number in 1..8) {
                    if (!isPlaying) break

                    val path = "sounds/drift/music/$number.mp3"

                    println("Пытаюсь загрузить: $path")

                    val stream = classLoader.getResourceAsStream(path)

                    println("Файл найден: ${stream != null}")

                    if (stream == null) {
                        println("ОШИБКА: файл не найден: $path")
                        isPlaying = false
                        break
                    }

                    try {
                        stream.use { input ->

                            val player = Player(input)
                            currentPlayer = player

                            println("Музыка загружена: $path")

                            try {
                                if (isPlaying) {
                                    println("НАЧИНАЮ ВОСПРОИЗВЕДЕНИЕ: $path")

                                    player.play()

                                    println("ВОСПРОИЗВЕДЕНИЕ ЗАВЕРШЕНО: $path")
                                }
                            } finally {
                                player.close()
                                currentPlayer = null
                            }
                        }

                    } catch (e: Exception) {
                        println("ОШИБКА MP3: ${e.message}")
                        e.printStackTrace()
                    }
                }
            }

            println("ПОТОК МУЗЫКИ ОСТАНОВЛЕН")

        }.apply {
            name = "GameMusicThread"
            isDaemon = true
            start()
        }
    }

    @Synchronized
    fun stop() {
        println("Останавливаем музыку")

        isPlaying = false

        currentPlayer?.close()
        currentPlayer = null

        musicThread?.interrupt()
        musicThread = null
    }
}
