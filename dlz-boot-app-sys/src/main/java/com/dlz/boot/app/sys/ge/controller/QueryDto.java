package com.dlz.boot.app.sys.ge.controller;

import com.dlz.db.modal.dto.Page;
import com.dlz.kit.json.JSONMap;
import lombok.Data;

import java.io.Serializable;

@Data
public class QueryDto implements Serializable {
    JSONMap param;
    Page page;
}