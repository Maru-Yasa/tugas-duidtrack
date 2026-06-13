.PHONY: clean build install run emulators emulator wait-for-device all watch

all:
	@echo "Available AVDs:"; \
	emulator -list-avds; \
	echo ""; \
	avd_name=$$(emulator -list-avds | head -n 1); \
	echo "Starting emulator: $$avd_name"; \
	emulator -avd "$$avd_name" -netdelay none -netspeed full &

build:
	./gradlew assembleDebug

clean:
	./gradlew clean

install: build
	./gradlew installDebug

emulators:
	emulator -list-avds

emulator:
	@if [ -z "$(AVD)" ]; then \
		echo "Usage: make emulator AVD=<avd_name>"; \
		echo "Available AVDs:"; \
		emulator -list-avds; \
		exit 1; \
	fi
	emulator -avd $(AVD) -netdelay none -netspeed full &

wait-for-device:
	adb wait-for-device
	adb shell getprop sys.boot_completed | grep -q 1 || (sleep 30 && adb wait-for-device && adb shell getprop sys.boot_completed | grep -q 1)

run: install
	adb wait-for-device
	adb shell am start -n com.example.duidtrack/.MainActivity

watch:
	@if ! command -v entr &> /dev/null; then \
		echo "entr not found. Install with: brew install entr"; \
		exit 1; \
	fi
	@echo "Watching for changes in app/src/... (Ctrl+C to stop)"
	@find app/src -name '*.kt' -o -name '*.xml' -o -name '*.gradle' | entr -s 'make run'
