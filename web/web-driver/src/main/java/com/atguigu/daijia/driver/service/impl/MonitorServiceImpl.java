package com.atguigu.daijia.driver.service.impl;

import com.atguigu.daijia.driver.client.CiFeignClient;
import com.atguigu.daijia.driver.service.FileService;
import com.atguigu.daijia.driver.service.MonitorService;
import com.atguigu.daijia.model.entity.order.OrderMonitorRecord;
import com.atguigu.daijia.model.form.order.OrderMonitorForm;
import com.atguigu.daijia.model.vo.order.TextAuditingVo;
import com.atguigu.daijia.order.client.OrderMonitorFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Slf4j
@Service
@SuppressWarnings({"unchecked", "rawtypes"})
public class MonitorServiceImpl implements MonitorService {
    @Autowired
    private FileService fileService;

    @Autowired
    private CiFeignClient ciFeignClient;

    @Autowired
    private OrderMonitorFeignClient orderMonitorFeignClient;
    @Override
    public Boolean upload(MultipartFile file, OrderMonitorForm orderMonitorForm) {
        // 1. 验证参数
        if (file == null || file.isEmpty()) {
            System.out.println("上传文件不能为空");
        }
        if(orderMonitorForm == null){
            System.out.println("orderMonitorForm不能为空");
        }
        if (orderMonitorForm.getOrderId() == null) {
            System.out.println("订单id不能为空");
        }
        if(orderMonitorForm.getContent()==null){
            System.out.println("监控内容不能为空");
        }

        System.out.println("file:"+file);
        System.out.println("orderMonitorForm:"+orderMonitorForm);
        String url = fileService.upload(file);
        OrderMonitorRecord orderMonitorRecord= new OrderMonitorRecord();
        orderMonitorRecord.setOrderId(orderMonitorForm.getOrderId());
        orderMonitorRecord.setFileUrl(url);
        orderMonitorRecord.setContent(orderMonitorForm.getContent());
        orderMonitorFeignClient.saveMonitorRecord(orderMonitorRecord);

        //增加文本内容审核
        TextAuditingVo textAuditingVo = ciFeignClient.textAuditing(orderMonitorForm.getContent()).getData();

        System.out.println("MonitorServiceImpl.java中textAuditingVo："+textAuditingVo);

        orderMonitorRecord.setResult(textAuditingVo.getResult());
        orderMonitorRecord.setKeywords(textAuditingVo.getKeywords());

        orderMonitorFeignClient.saveMonitorRecord(orderMonitorRecord);
        return true;
    }
}
