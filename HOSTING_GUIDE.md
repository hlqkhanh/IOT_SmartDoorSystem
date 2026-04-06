Connect ESP, Laptop cùng Wifi



Run file **flask\_server\_AUTHORIZE2.py**

Update **FLASK\_IP** trong ESP Code: **ESP\_Project4.ino**

Nạp lại code cho ESP sau đó lấy ra địa chỉ IP của ESP



Update **ESP\_ID** trong **entity.IPAddress.java**

Update **esp addr** trong **ngrok.yml**

Update **ESP\_ID** trong **flask\_server\_AUTHORIZE2.py**



Run **ngrok start --all** trong Terminal

Update link ngrok trong **entity.IPAddress.java**

* &nbsp;	80: ESP\_ID
* &nbsp;	8080: TOMCAT\_SERVER
* &nbsp;	5000: FLASK\_SERVER



Run project java\_web IOT\_Web\_AUTHORIZE

Mở link \[tomcat\_ngrok]/IOT201\_AUTHORIZE





