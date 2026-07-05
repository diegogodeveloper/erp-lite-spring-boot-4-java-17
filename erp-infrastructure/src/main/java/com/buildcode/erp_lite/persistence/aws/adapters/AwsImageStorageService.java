package com.buildcode.erp_lite.persistence.aws.adapters;

import com.buildcode.erp_lite.exception.MyBussinessException;
import com.buildcode.erp_lite.persistence.aws.models.AwsConfigModel;
import com.buildcode.erp_lite.ports.ImageStorageService;
import com.buildcode.erp_lite.product.ProductImage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.S3Exception;

/**
 *   aws image storage service
 *
 */ /**
 *  aws image storage service
 *
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AwsImageStorageService implements ImageStorageService {

    private final S3Client s3Client;
    private final AwsConfigModel awsConfigModel;

    @Override
    public ProductImage upload(String imageName, byte[] imageData) {
        try{
            final var key = this.getKeyFromUrl("products/"+imageName);
            final var putObjectReuqest = PutObjectRequest
                    .builder().bucket(awsConfigModel.bucketName())
                    .key(key)
                    .contentType(this.determineContentType(imageName))
                    .contentLength((long) imageData.length)
                    .build();

            this.s3Client.putObject(putObjectReuqest, RequestBody.fromBytes(imageData));
            final var imgUrl = this.buildUrlImg(key);
            log.info("Image {} uploaded successfully", imageName);

            return new ProductImage(imgUrl);
        }catch(S3Exception exception){
            log.error("S3Exception:{}",exception.getMessage());
            throw new MyBussinessException("Error delete image {}"+exception.getMessage());
        }catch (Exception ex){
            log.error("Exception:{}",ex.getMessage());
            throw  new MyBussinessException("Error delete image {}"+ex);
        }
    }

    @Override
    public void delete(ProductImage image) {
        try{

            final var key = this.getKeyFromUrl(image.imageUrl());
            final var deleteObjectRequest = DeleteObjectRequest
                    .builder().
                    bucket(awsConfigModel.bucketName())
                    .key(key)
                    .build();

            this.s3Client.deleteObject(deleteObjectRequest);
            log.info("Delete image success: {}", image.imageUrl());

        }catch(S3Exception exception){
            log.error("S3Exception:{}",exception.getMessage());
            throw new MyBussinessException("Error delete image {}"+exception.getMessage());
        }catch (Exception ex){
            log.error("Exception:{}",ex.getMessage());
            throw  new MyBussinessException("Error delete image {}"+ex);
        }

    }

    @Override
    public byte[] download(ProductImage image) {
        try{
            final var key = this.getKeyFromUrl(image.imageUrl());

            final var getObjectRequest = GetObjectRequest
                    .builder().
                    bucket(awsConfigModel.bucketName())
                    .key(key)
                    .build();

            final var bytes = this.s3Client.getObjectAsBytes(getObjectRequest).asByteArray();
            log.info("Download image {} bytes from S3", bytes.length);
            return bytes;
        }catch(S3Exception exception){
            log.error("S3Exception:{}",exception.getMessage());
            throw new MyBussinessException("Error downloading image {}"+exception.getMessage());
        }catch (Exception ex){
            log.error("Exception:{}",ex.getMessage());
            throw  new MyBussinessException("Error downloading image {}"+ex);
        }
    }


    private String getKeyFromUrl(String url) {
        var bucketName = awsConfigModel.bucketName();
        var parts = url.split("/"+bucketName+"/");

        if(parts.length>1){
            return parts[1];
        }
        log.warn("No bucket name found for url {}", url);
        return url;
    }

    private String buildUrlImg(String key){
        final var placeholder = "%s/%s/%s";
        return String.format(
                placeholder,
                this.awsConfigModel.endpoint(),
                this.awsConfigModel.bucketName(),
                key);
    }

    private String determineContentType(String fileName) {
        final var extension = fileName.substring(fileName.lastIndexOf('.')+1).toLowerCase();
        return switch (extension){
            case "jpg" -> "image/jpeg";
            case "png" -> "image/png";
            case "webp" -> "image/webp";
            default -> "application/octet-stream";
        };
    }
}
