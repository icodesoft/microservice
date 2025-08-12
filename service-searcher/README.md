## 系统版本
springboot: 2.7.18
JDK: 1.8
apache.tika: 2.9.1
elasticsearch: 8.11.0
google.zxing: 3.4.1

## 安装mysql + redis + elasticsearch
```shell
docker pull mysql:5.6.40
docker run -itd --name mysql -p 3306:3306 -e MYSQL_ROOT_PASSWORD=root mysql:5.6.40

docker pull redis:6.2.6
docker run -itd --name redis -p 6379:6379 redis:6.2.6

docker run -it -d  --name elasticsearch -p 9200:9200 -p 9300:9300 -e "discovery.type=single-node" -e  "ES_JAVA_OPTS=-Xms512m -Xmx512m" docker.1ms.run/library/elasticsearch:8.11.0
## 禁用所有https访问以及证书配置
docker cp elasticsearch.yml elasticsearch:/usr/share/elasticsearch/config/
```

## 安装 tesseract以及中文语言包
```shell
brew install tesseract

tesseract --version

tesseract --list-langs

cd /usr/local/share/tessdata
curl -L -O https://github.com/tesseract-ocr/tessdata/raw/main/chi_sim.traineddata

tesseract zh.png output -l chi_sim+eng
```