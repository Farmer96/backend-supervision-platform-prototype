# 文件服务

## 支持本地、minio、fast dfs，配置哪个用哪个，都配置的话默认本地

> file-local:
>> + prefix: /dev
>>+ domain: http://localhost:8080
>>+ path: E:/upload/auth-center

> file-minio:
>> + url: http://localhost:9000
>>+ access-key: minio_dev
>>+ secret-key: minio_dev
>>+ bucket-name: dev

> file-fdfs:
>> + domain: http://192.168.1.200:8888

### 使用fast dfs需要配置

> fdfs:
>> tracker-list:
>>> -192.168.1.200:22122