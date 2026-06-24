.PHONY: build test up down logs k6

build:
	./gradlew clean bootJar

test:
	./gradlew test

up:
	docker compose up -d --build

down:
	docker compose down -v

logs:
	docker compose logs -f app

k6:
	k6 run k6/reservation_spike.js
