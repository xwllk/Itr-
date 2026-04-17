FROM harbor.tianhecloud.com:54616/tidavaless_base/alpine-java:openjdk17_cn_slim

LABEL maintainer="ushare@qq.com"

RUN mkdir -p /chery/demand

WORKDIR /chery/demand

EXPOSE 8081

COPY ./target/demand-biz.jar ./app.jar

ENTRYPOINT java ${JAVA_OPTS} --add-opens java.base/java.lang=ALL-UNNAMED --add-opens java.base/java.lang.reflect=ALL-UNNAMED -Djava.security.egd=file:/dev/./urandom -jar app.jar

