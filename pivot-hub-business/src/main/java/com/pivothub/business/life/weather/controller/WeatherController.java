package com.pivothub.business.life.weather.controller;

import com.pivothub.business.annotation.MenuPermission;
import com.pivothub.business.life.weather.service.WeatherService;
import com.pivothub.common.result.Result;
import com.pivothub.pojo.dto.business.life.weather.WeatherAddDto;
import com.pivothub.pojo.vo.business.life.weather.WeatherCityVo;
import com.pivothub.pojo.vo.business.life.weather.WeatherVo;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@MenuPermission("life_weather")
@RequestMapping("/business/life/weather")
public class WeatherController {
    @Autowired
    private WeatherService weatherService;

    @GetMapping("/districts")
    public Result<List<WeatherCityVo>> districts() {
        return Result.success(weatherService.districts());
    }

    @GetMapping("/list")
    public Result<List<WeatherVo>> list() {
        return Result.success(weatherService.list());
    }

    @PostMapping("/add")
    public Result<String> add(@Valid @RequestBody WeatherAddDto dto) {
        return Result.success(weatherService.add(dto.getAdcode()));
    }

    @DeleteMapping("/delete")
    public Result<Object> delete(@RequestParam("uuid") String uuid) {
        weatherService.delete(uuid);
        return Result.success();
    }
}
