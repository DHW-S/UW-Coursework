ifeq ($(OS),Windows_NT)
    SEP := ;
else
    SEP := :
endif

SOURCES := $(wildcard calendar/*.java)

SUBMISSION_FILES := \
    Makefile \
    README.md \
    $(wildcard calendar/*.java) \
    $(wildcard static/*) \
    $(wildcard lib/*.jar)

.PHONY: compile run test clean submission

compile:
	javac --release 17 -d . -cp "lib/*$(SEP)." $(SOURCES)

run: compile
	java -cp "lib/*$(SEP)." calendar.CalendarWebApp

test: compile
	java -cp "lib/*$(SEP)." org.junit.platform.console.ConsoleLauncher execute --scan-classpath --classpath . --include-package calendar

clean:
	rm -f calendar/*.class submission.zip

submission:
	rm -f submission.zip
	zip submission.zip $(SUBMISSION_FILES)