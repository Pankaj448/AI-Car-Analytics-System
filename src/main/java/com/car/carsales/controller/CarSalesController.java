package com.car.carsales.controller;

import com.car.carsales.common.response.ApiResponse;
import com.car.carsales.dto.MonthlyCountDto;
import com.car.carsales.dto.UploadSalesResponse;
import com.car.carsales.dto.YearlyCountDto;
import com.car.carsales.service.CarSalesService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/car-sales")
public class CarSalesController {

    private CarSalesService carSalesService;
    @Autowired
    public CarSalesController(CarSalesService carSalesService) {

        this.carSalesService = carSalesService;
    }

    @PostMapping("/upload-csv")
    public ResponseEntity<ApiResponse<UploadSalesResponse>> uploadFile(@RequestParam("file")MultipartFile file) throws IOException {
        if(file.isEmpty()){

            UploadSalesResponse response = new UploadSalesResponse(0, 0, 0);

            ApiResponse<UploadSalesResponse> apiResponse = new ApiResponse<>(
                    false,
                    "file is Empty",
                     response,
                    HttpStatus.BAD_REQUEST.value());

            return new ResponseEntity<>(apiResponse,HttpStatus.BAD_REQUEST);
        }

        UploadSalesResponse response =carSalesService.uploadCsv(file);

        ApiResponse<UploadSalesResponse> apiResponse = getApiResponse(response);


        return ResponseEntity.ok(apiResponse);
    }

    private static ApiResponse<UploadSalesResponse> getApiResponse(UploadSalesResponse response) {
        String message;
        boolean success;
        if(response.getFailedCount() == 0){
            message = " All Records are Upload Successful";
            success = true;
        }else if(response.getSuccessCount() == 0){
            message="All Records are fail to upload";
            success = false;

        }
        else{
            message = response.getFailedCount() + " Records are Upload Failed";
            success = false;
        }
        return new ApiResponse<UploadSalesResponse>(success,message,response,HttpStatus.OK.value());
    }

    @GetMapping("/yearly-count")
    public ResponseEntity< ApiResponse<List<YearlyCountDto>>> yearlyCount(){

        List<YearlyCountDto> carCount = carSalesService.getYearlyCount();
        ApiResponse<List<YearlyCountDto>> apiResponse = new ApiResponse<List<YearlyCountDto>>(
                true,
                "Data Read Successfully",
                carCount,
                HttpStatus.OK.value());

        return new ResponseEntity<>(apiResponse,HttpStatus.OK);


    }

    //MOnthly count api
    @GetMapping("/monthly-count")
    public ResponseEntity<ApiResponse<List<MonthlyCountDto>>> getMonthlyCountByYear(@RequestParam  int year){
        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Monthly Data Read Successfully",
                        carSalesService.getMonthlyCountByYear(year),
                        HttpStatus.OK.value()
                )
        );
    }

}
