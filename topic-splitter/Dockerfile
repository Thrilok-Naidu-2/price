FROM alpine:3.1

RUN apk add --update --no-cache libc-dev g++ libxml2-dev
RUN apk add --update --no-cache libc-dev g++ libxslt-dev

RUN apk add --update python py-pip

COPY requirements.txt .

RUN pip install -r requirements.txt

COPY price_topic_splitter.py price_topic_splitter.py

COPY application.yaml application.yaml

ENV PRICE_TYPE="retail"

ENTRYPOINT ["python", "price_topic_splitter.py"]