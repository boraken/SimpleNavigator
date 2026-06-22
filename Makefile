# SimpleNavigator build script.
#
# Standard GNU targets: all, clean, test, s21_graph, s21_graph_algorithms.
# Extra targets: s21_structures, run.

# Overridable from the command line: make all JAVAC=/path/to/javac
JAVAC ?= javac
JAVA  ?= java -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8
JAR   ?= jar

SRC_DIR   = src
BUILD_DIR = build
CLASSES   = $(BUILD_DIR)/classes

JAVAC_FLAGS = -encoding UTF-8 -d $(CLASSES)

.PHONY: all clean test run s21_graph s21_graph_algorithms s21_structures app

all: s21_structures s21_graph s21_graph_algorithms app

# Custom Stack/Queue library. A "static library" in Java terms is a jar of classes.
s21_structures:
	mkdir -p $(CLASSES)
	$(JAVAC) $(JAVAC_FLAGS) $(SRC_DIR)/s21/structures/*.java
	$(JAR) cf $(BUILD_DIR)/s21_structures.jar -C $(CLASSES) s21/structures
	@echo "Собрано: $(BUILD_DIR)/s21_structures.jar"

s21_graph:
	mkdir -p $(CLASSES)
	$(JAVAC) $(JAVAC_FLAGS) $(SRC_DIR)/s21/graph/*.java
	$(JAR) cf $(BUILD_DIR)/s21_graph.jar -C $(CLASSES) s21/graph
	@echo "Собрано: $(BUILD_DIR)/s21_graph.jar"

s21_graph_algorithms: s21_graph s21_structures
	$(JAVAC) $(JAVAC_FLAGS) -cp $(CLASSES) $(SRC_DIR)/s21/algorithms/*.java
	$(JAR) cf $(BUILD_DIR)/s21_graph_algorithms.jar -C $(CLASSES) s21/algorithms
	@echo "Собрано: $(BUILD_DIR)/s21_graph_algorithms.jar"

# Executable jar (flag `e` sets Main-Class). Packages are listed explicitly so test
# classes never leak into the distributable jar even after a `make test` run.
app: s21_graph_algorithms
	$(JAVAC) $(JAVAC_FLAGS) -cp $(CLASSES) $(SRC_DIR)/s21/view/*.java
	$(JAR) cfe $(BUILD_DIR)/SimpleNavigator.jar s21.view.ConsoleApp \
		-C $(CLASSES) s21/structures -C $(CLASSES) s21/graph \
		-C $(CLASSES) s21/algorithms -C $(CLASSES) s21/view
	@echo "Собрано: $(BUILD_DIR)/SimpleNavigator.jar"

# AllTests exits with code 1 on any failure, failing the make target.
test: s21_graph_algorithms
	$(JAVAC) $(JAVAC_FLAGS) -cp $(CLASSES) $(SRC_DIR)/s21/test/*.java
	$(JAVA) -cp $(CLASSES) s21.test.AllTests

run: app
	$(JAVA) -jar $(BUILD_DIR)/SimpleNavigator.jar

clean:
	rm -rf $(BUILD_DIR)
	@echo "Очищено."
