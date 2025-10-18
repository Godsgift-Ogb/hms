package com.enovission.hms.repo;

import com.enovission.hms.entity.DocUploadFile;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DoctorUploadRepo extends JpaRepository<DocUploadFile, Long> {

}
