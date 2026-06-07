# Répertoires
SRC_DIR = src
BIN_DIR = bin
LIB_DIR = lib
LIB_JAR = $(LIB_DIR)/json-20231013.jar

# Fichiers source
SRC = $(shell find $(SRC_DIR)/tablut -name "*.java")

# Classe principale
MAIN_CLASS = tablut.Main

# Détection OS
UNAME_S := $(shell uname -s)
ifeq ($(OS),Windows_NT)
    IS_WINDOWS = 1
else ifneq (,$(findstring MINGW,$(UNAME_S)))
    IS_WINDOWS = 1
else
    IS_WINDOWS = 0
endif

# Commandes selon OS
ifeq ($(IS_WINDOWS),1)
    MKDIR = if not exist $(BIN_DIR) mkdir $(BIN_DIR)
    RM_CLASS = del /Q $(BIN_DIR)\*.class
    PATHSEP = ;
    FIND_SRC = dir /b /s $(SRC_DIR)\tablut\*.java
else
    MKDIR = mkdir -p $(BIN_DIR)
    RM_CLASS = find $(BIN_DIR) -name "*.class" -type f -delete
    PATHSEP = :
    FIND_SRC = find $(SRC_DIR)/tablut -name "*.java"
endif

# Recalculer SRC selon OS (important)
SRC := $(shell $(FIND_SRC))

# Classpath (séparateur dépendant OS)
CLASSPATH = $(LIB_JAR)$(PATHSEP)$(BIN_DIR)$(PATHSEP)res

# Cible par défaut
all: compile

# Compilation
compile:
	@echo "Compilation des fichiers Java..."
	@$(MKDIR)
	@javac -cp $(LIB_JAR) -d $(BIN_DIR) $(SRC)
	@echo "Compilation terminée."

# Exécution
run: compile
	@echo "Lancement de l'application..."
	@java -cp $(CLASSPATH) $(MAIN_CLASS)

# Nettoyage
clean:
	@echo "Nettoyage des fichiers compilés..."
	@$(RM_CLASS)
	@echo "Nettoyage terminé."

# Recompilation forcée
rebuild: clean all

.PHONY: all compile run clean rebuild
