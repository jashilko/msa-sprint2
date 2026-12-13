package main

import (
	"fmt"
	"log"
	"net/http"
	"os"
)

func main() {
	// Версия сервиса задаётся через переменную окружения
	version := os.Getenv("SERVICE_VERSION")
	if version == "" {
		version = "v1"
	}

	mux := http.NewServeMux()

	// Проверка работоспособности и определение версии
	mux.HandleFunc("/ping", func(w http.ResponseWriter, r *http.Request) {
		fmt.Fprintf(w, "pong-%s", version)
	})

	// Проверка готовности
	mux.HandleFunc("/ready", func(w http.ResponseWriter, r *http.Request) {
		fmt.Fprint(w, "ready")
	})

	// Информация о версии сервиса
	mux.HandleFunc("/version", func(w http.ResponseWriter, r *http.Request) {
		fmt.Fprint(w, version)
	})

	log.Printf("Booking Service %s running on :8080", version)

	log.Fatal(http.ListenAndServe(":8080", mux))
}