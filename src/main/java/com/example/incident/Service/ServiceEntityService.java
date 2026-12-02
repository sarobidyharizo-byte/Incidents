package com.example.incident.Service;

import com.example.incident.Exception.ResourceNotFoundException;
import com.example.incident.Model.ServiceEntity;
import com.example.incident.Repository.ServiceEntityRepository;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

@org.springframework.stereotype.Service
public class ServiceEntityService {

    @Autowired
    private ServiceEntityRepository serviceEntityRepository;

    public List<ServiceEntity> findAll() {
        return serviceEntityRepository.findAll();
    }

    public ServiceEntity findByCode(String codeService) {
        return serviceEntityRepository.findById(codeService)
                .orElseThrow(() -> new ResourceNotFoundException("Service", codeService));
    }

    public ServiceEntity create(ServiceEntity service) {
        return serviceEntityRepository.save(service);
    }

    public ServiceEntity update(String codeService, ServiceEntity service) {
        ServiceEntity existing = findByCode(codeService);
        existing.setLibelle(service.getLibelle());
        existing.setCodeDirection(service.getCodeDirection());
        return serviceEntityRepository.save(existing);
    }

    public void delete(String codeService) {
        ServiceEntity existing = findByCode(codeService);
        serviceEntityRepository.delete(existing);
    }
}
