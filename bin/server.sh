#!/bin/bash

# 获取当前脚本所在目录
SCRIPT_DIR="$( cd "$( dirname "${BASH_SOURCE[0]}" )" && pwd )"

# 查找当前目录下唯一的.jar文件作为JAR_NAME
JAR_FILE=$(find $SCRIPT_DIR -maxdepth 1 -type f -name "*.jar")

if [ -z "$JAR_FILE" ]; then
    echo "ERROR: No .jar file found in the current directory"
    exit 1
fi

JAR_NAME=$(basename "$JAR_FILE")
SERVER_NAME=$(basename "$JAR_NAME" .jar)

COMMAND="$1"
ENV="$2"


JASYPT=""
IP=""
while [[ $# -gt 0 ]]; do
    key="$1"
    case $key in
        --JASYPT=*)
        JASYPT="${key#*=}"
        shift # 移除已处理的参数
        ;;
        --IP=*)
        IP="${key#*=}"
        shift # 移除已处理的参数
        ;;
        *)  # 忽略其他参数
        shift
        ;;
    esac
done

JASYPT_STR=""
if [ -n "$JASYPT" ] ;then
    JASYPT_STR="--JASYPT=$JASYPT"
    echo "JASYPT is $JASYPT"
fi

IP_STR=""
if [ -n "$IP" ] ;then
    IP_STR="--IP=$IP"
    echo "IP is $IP"
fi


nohup_command="start.sh $SERVER_NAME $JAR_NAME $ENV $JASYPT_STR $IP_STR"
cd $SCRIPT_DIR
if [ "$COMMAND" = "start" ]; then
    sh $nohup_command
elif [ "$COMMAND" = "stop" ]; then
    sh stop.sh $SERVER_NAME
elif [ "$COMMAND" = "restart" ]; then
    sh stop.sh $SERVER_NAME
    sleep 5   # 等待5秒，确保服务完全停止
    sh $nohup_command
else
    echo "ERROR: Please input argument: start, stop or restart"
    exit 1
fi
echo "server.sh : $nohup_command"
