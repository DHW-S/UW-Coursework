ifeq ($(OS),Windows_NT)
    SEP := ;
else
    SEP := :
endif

SOURCES := $(wildcard inventory/*.java)

# Files you should upload to Gradescope (everything except the spec).
SUBMISSION_FILES := \
    inventory/InventoryImpl.java \
    inventory/InventorySpecTest.java \
    inventory/InventoryImplTest.java \
    inventory/InventoryWebApp.java \
    $(wildcard static/*)

.PHONY: compile run test clean submission

compile:
	javac -d . -cp "lib/*$(SEP)." $(SOURCES)

run: compile
	java -cp "lib/*$(SEP)." inventory.InventoryWebApp

test: compile
	java -cp "lib/*$(SEP)." org.junit.platform.console.ConsoleLauncher execute --scan-classpath --classpath .

clean:
	rm -rf inventory/*.class submission.zip

# Bundle the files listed above into submission.zip for upload to Gradescope.
submission:
	rm -f submission.zip
	zip submission.zip $(SUBMISSION_FILES)

