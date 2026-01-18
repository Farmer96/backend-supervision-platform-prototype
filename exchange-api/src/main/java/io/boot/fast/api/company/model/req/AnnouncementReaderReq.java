package io.boot.fast.api.company.model.req;

import lombok.Data;

@Data
public class AnnouncementReaderReq {

    private Long announcementId;

    private String readerId;        //

    private String readerName;      //

}
