package main

import (
	"fmt"
	"log"
	"net/http"
	"os"
)

func main() {
	enableFeatureX := os.Getenv("ENABLE_FEATURE_X") == "true"

	mux := http.NewServeMux()

	// Проверка работоспособности сервиса
	mux.HandleFunc("/ping", func(w http.ResponseWriter, r *http.Request) {
		fmt.Fprint(w, "pong")
	})

	// Проверка готовности сервиса
	mux.HandleFunc("/ready", func(w http.ResponseWriter, r *http.Request) {
		fmt.Fprint(w, "ready")
	})

	// Функциональность доступна только при включённом фича-флаге
	if enableFeatureX {
		mux.HandleFunc("/feature", func(w http.ResponseWriter, r *http.Request) {
			fmt.Fprint(w, "Feature X is enabled!")
		})
	}

	log.Printf("Server running on :8080, Feature X: %t", enableFeatureX)

	log.Fatal(http.ListenAndServe(":8080", mux))
}