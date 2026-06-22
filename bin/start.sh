#!/bin/bash

cd `dirname $0`
BIN_DIR=`pwd`
cd ..
DEPLOY_DIR=`pwd`
CONF_DIR=$DEPLOY_DIR/config

if [ ! -n "$1" ] ;then
    echo "Please Use: sh server.sh start "
    exit 1
fi

if [ ! -n "$2" ] ;then
    echo "Please Use: sh server.sh start "
    exit 1
fi

SERVER_NAME="$1"
JAR_NAME="$2"

ACTIVE="develop"

if [ "$3" = "product" ]; then
  ACTIVE="product"
fi

if [ "$3" = "production" ]; then
  ACTIVE="production"
fi

if [ "$3" = "test" ]; then
  ACTIVE="test"
fi

echo "Active profile is $ACTIVE!"

PIDS=`ps -f | grep java | grep "$CONF_DIR" |awk '{print $2}'`

if [ -n "$PIDS" ]; then
  echo "ERROR: The $SERVER_NAME already started!"
  echo "PID: $PIDS"
  exit 1
fi

JASYPT=""
JASYPT_SET=false
IPSTR=""
IPSTR_SET=""
while [[ $# -gt 0 ]]; do
    key="$1"
    case $key in
        --JASYPT=*)
        JASYPT="${key#*=}"
        JASYPT_SET=true
        shift # 移除已处理的参数
        ;;
        --IP=*)
        IPSTR="${key#*=}"
        IPSTR_SET=true
        shift # 移除已处理的参数
        ;;
        *)  # 忽略其他参数
        shift
        ;;
    esac
done

LOGS_DIR=/opt/app/logs
if [ ! -d $LOGS_DIR ]; then
  mkdir -p $LOGS_DIR
fi
if [ "$ACTIVE" = "product" ] || [ "$ACTIVE" = "production" ]; then
  JAVA_MEM_OPTS="-Xms1024m -Xmx1024m"
else
  JAVA_MEM_OPTS="-Xms512m -Xmx512m"
fi

if [ "$JASYPT_SET" = true ]; then
    JASYPT_OPTS="--jasypt.encryptor.password=$JASYPT"
else
    JASYPT_OPTS=""
fi

if [ "$IPSTR_SET" = true ]; then
    DUBBO_IP_OPTS="-DDUBBO_IP_TO_REGISTRY=$IPSTR"
else
    DUBBO_IP_OPTS=""
fi

echo "密码 : $JASYPT"
CONFIG_FILES="$DUBBO_IP_OPTS "
nohup_command="nohup java $JAVA_MEM_OPTS $CONFIG_FILES -jar $DEPLOY_DIR/bin/$JAR_NAME --spring.profiles.active=$ACTIVE $JASYPT_OPTS> $LOGS_DIR/$SERVER_NAME-$ACTIVE.log 2>&1 &"
echo "nohup command: $nohup_command"

eval $nohup_command
echo "OK!"
PIDS=`ps -f | grep java | grep "$DEPLOY_DIR" | awk '{print $2}'`
echo "PID: $PIDS"