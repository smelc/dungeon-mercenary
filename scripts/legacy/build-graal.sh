#!/bin/bash

# Author smelC (https://github.com/smelc)

function run() {
        echo "$@"
        $@
}

which native-image || { echo "native-image isn't available. Exiting."; exit 1; }
[[ ! -z "$GRAAL_DIR" ]] || { echo "GRAAL_DIR must be set. Exiting."; exit 1; }
[[ ! -z "$GRAAL_JAVA_HOME" ]] || { echo "GRAAL_JAVA_HOME must be set. Exiting."; exit 1; }
echo "Setting JAVA_HOME to GRAAL_JAVA_HOME"
echo "export JAVA_HOME=$GRAAL_JAVA_HOME"
export JAVA_HOME=$GRAAL_JAVA_HOME

JAR=""

for ARG in $@
do
        case $ARG in "-j"|"--jar")
                                JAR=" "  # See case *) too
                                ;;
                        "-h"|"--help")
                                echo "Generates a native executable using Oracle's native-image from a standalone jar"
                                echo "$0 [--help|-h] -j|--jar jar_file"
                                exit 0
                                ;;
                        *)
                                if [[ "$JAR" == " " ]]
                                then
                                        JAR="$ARG"
                                        echo "Recognizing --jar $JAR"
                                else
                                        echo "Unrecognized argument: $ARG"
                                        exit 1
                                fi
                                ;;
        esac
done

[[ ! -z "$JAR" ]] || { echo "--jar some_jar_file must be specified. Exiting."; exit 1; }
[[ -e "$JAR" ]] || { echo "$JAR doesn't exist. Exiting."; exit 1; }

if [[ -e "graal-substs" ]]
then
        echo "Directory graal-substs exists: compiling substitutions"
        [[ -e "$GRAAL_DIR/substratevm/mxbuild/dists/svm.jar" ]] || { echo "$GRAAL_DIR/substratevm/mxbuild/dists/svm.jar should exist. Exiting."; exit 1; }
        run cd graal-substs
        run rm *.class
        echo "javac -cp $GRAAL_DIR/substratevm/mxbuild/dists/svm.jar:../$JAR *.java"
        javac -cp $GRAAL_DIR/substratevm/mxbuild/dists/svm.jar:../$JAR *.java || { echo "Substitutions cannot be compiled"; exit 1; }
        run cd -
        SUBSTS_ARG="-cp graal-substs"
fi

JAR_UNZIP_DIR="/tmp/$RANDOM"
[[ ! -e "$JAR_UNZIP_DIR" ]] || run rm -Rf $JAR_UNZIP_DIR
run mkdir -p "$JAR_UNZIP_DIR"

run cp $JAR "$JAR_UNZIP_DIR/."
run cd "$JAR_UNZIP_DIR"
run unzip `basename $JAR` > /dev/null || { echo "Cannot unzip `pwd`/`basename $JAR`. Exiting."; exit 1; }
run cd -

run native-image -Djava.library.path="$JAR_UNZIP_DIR" $SUBSTS_ARG --no-server -jar "$JAR"
