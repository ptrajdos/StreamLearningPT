MVN ?= mvn
MVN_FLAGS ?= -B -Dgpg.skip
JDKS ?= 11 17 21 25

.PHONY: all build compile test test-all package install javadoc deps clean help

all: package

help:
	@echo "Targets:"
	@echo "  compile  - compile main and test sources"
	@echo "  test     - run unit tests"
	@echo "  test-all - run unit tests on each JDK in JDKS (default: 11 17 21 25)"
	@echo "  package  - build jars and distribution zip (runs tests)"
	@echo "  build    - package without running tests"
	@echo "  install  - install into the local Maven repository"
	@echo "  javadoc  - generate API docs into doc/"
	@echo "  deps     - show the dependency tree"
	@echo "  clean    - remove build outputs"

compile:
	$(MVN) $(MVN_FLAGS) test-compile

test:
	$(MVN) $(MVN_FLAGS) test

test-all:
	JDKS="$(JDKS)" MVN="$(MVN)" MVN_FLAGS="$(MVN_FLAGS)" scripts/test-jdks.sh clean test

package:
	$(MVN) $(MVN_FLAGS) package

build:
	$(MVN) $(MVN_FLAGS) -DskipTests package

install:
	$(MVN) $(MVN_FLAGS) install

javadoc:
	$(MVN) $(MVN_FLAGS) javadoc:javadoc

deps:
	$(MVN) $(MVN_FLAGS) dependency:tree

clean:
	$(MVN) $(MVN_FLAGS) clean
