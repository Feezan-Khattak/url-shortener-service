package com.url.shortner.service;

import com.url.shortner.configs.properties.AppProps;
import com.url.shortner.entities.UrlMapping;
import com.url.shortner.repositories.UrlMappingRepository;
import com.url.shortner.utils.Base62;
import lib.idgen.SnowflakeIdGenerator;
import org.springframework.stereotype.Service;

@Service
public class UrlService {
   private final AppProps appProps;
   private final SnowflakeIdGenerator idGenerator;
   private final UrlMappingRepository repository;

   public UrlService(AppProps appProps, SnowflakeIdGenerator idGenerator, UrlMappingRepository repository) {
      this.appProps = appProps;
      this.idGenerator = idGenerator;
      this.repository = repository;
   }

   public String shortenUrl(String longUrl) {
      long id = idGenerator.nextId();
      String shortCode = Base62.encode(id);

      UrlMapping entity = new UrlMapping();
      entity.setId(id);
      entity.setShortCode(shortCode);
      entity.setLongUrl(longUrl);

      repository.save(entity);

      return appProps.getBaseUrl() + "/" + shortCode;
   }
}
