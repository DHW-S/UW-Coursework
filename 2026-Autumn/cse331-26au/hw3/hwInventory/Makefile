ifeq ($(OS),Windows_NT)
    SEP := ;
else
    SEP := :
endif

SOURCES := $(wildcard *.java)

# Files you should upload to Gradescope (everything except the spec).
SUBMISSION_FILES := \
    InventoryImpl.java \
    InventorySpecTest.java \
    InventoryImplTest.java \
    InventoryTerminalApp.java

.PHONY: compile run test submission clean

test: compile
	java -cp "lib/*$(SEP)." org.junit.platform.console.ConsoleLauncher execute --scan-classpath --classpath .

compile:
	javac -d . -cp "lib/*$(SEP)." $(SOURCES)

run: compile
	java InventoryTerminalApp

# Bundle the four submission files into submission.zip for upload to Gradescope.
submission:
	rm -f submission.zip
	zip submission.zip $(SUBMISSION_FILES)

clean:
	rm -f *.class submission.zip
