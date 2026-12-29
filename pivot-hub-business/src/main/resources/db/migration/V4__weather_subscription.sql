DROP TABLE IF EXISTS biz_weather_city;

CREATE TABLE biz_weather_city (
    uuid VARCHAR(32) NOT NULL PRIMARY KEY,
    user_id VARCHAR(32) NOT NULL,
    province VARCHAR(64) NOT NULL,
    city_name VARCHAR(64) NOT NULL,
    adcode CHAR(6) NOT NULL,
    sort INT NOT NULL DEFAULT 0,
    create_time DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    update_time DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
    UNIQUE KEY uk_weather_user_city (user_id, adcode)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='天气助手关注城市表';
