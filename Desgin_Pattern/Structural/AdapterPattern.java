package Structural;

import java.util.*;

// Target Interface - What our application uses
interface IFileStorage {
    boolean upload(String fileName, byte[] data);
    byte[] download(String fileName);
    boolean delete(String fileName);
    List<String> listFiles();
}

// ============================================================================
// ADAPTEE 1: Amazon S3 (Third-party service with its own API)
// ============================================================================
class AmazonS3Service {
    private Map<String, byte[]> s3Bucket = new HashMap<>();
    
    public void putObject(String bucketName, String key, byte[] content) {
        System.out.println("[AWS S3] Putting object: " + key + " to bucket: " + bucketName);
        s3Bucket.put(key, content);
    }
    
    public byte[] getObject(String bucketName, String key) {
        System.out.println("[AWS S3] Getting object: " + key + " from bucket: " + bucketName);
        return s3Bucket.get(key);
    }
    
    public void deleteObject(String bucketName, String key) {
        System.out.println("[AWS S3] Deleting object: " + key + " from bucket: " + bucketName);
        s3Bucket.remove(key);
    }
    
    public List<String> listObjects(String bucketName) {
        System.out.println("[AWS S3] Listing objects in bucket: " + bucketName);
        return new ArrayList<>(s3Bucket.keySet());
    }
}

// Adapter for S3
class S3Adapter implements IFileStorage {
    private AmazonS3Service s3Service;
    private String bucketName;
    
    public S3Adapter(String bucketName) {
        this.s3Service = new AmazonS3Service();
        this.bucketName = bucketName;
        System.out.println("S3Adapter initialized for bucket: " + bucketName);
    }
    
    @Override
    public boolean upload(String fileName, byte[] data) {
        try {
            s3Service.putObject(bucketName, fileName, data);
            return true;
        } catch (Exception e) {
            System.err.println("S3 upload failed: " + e.getMessage());
            return false;
        }
    }
    
    @Override
    public byte[] download(String fileName) {
        return s3Service.getObject(bucketName, fileName);
    }
    
    @Override
    public boolean delete(String fileName) {
        try {
            s3Service.deleteObject(bucketName, fileName);
            return true;
        } catch (Exception e) {
            System.err.println("S3 delete failed: " + e.getMessage());
            return false;
        }
    }
    
    @Override
    public List<String> listFiles() {
        return s3Service.listObjects(bucketName);
    }
}

// ============================================================================
// ADAPTEE 2: Azure Blob Storage (Different API structure)
// ============================================================================
class AzureBlobService {
    private Map<String, byte[]> blobContainer = new HashMap<>();
    
    public boolean uploadBlob(String containerName, String blobName, byte[] data) {
        System.out.println("[Azure Blob] Uploading blob: " + blobName + 
            " to container: " + containerName);
        blobContainer.put(blobName, data);
        return true;
    }
    
    public byte[] downloadBlob(String containerName, String blobName) {
        System.out.println("  [Azure Blob] Downloading blob: " + blobName + 
            " from container: " + containerName);
        return blobContainer.get(blobName);
    }
    
    public boolean removeBlob(String containerName, String blobName) {
        System.out.println("  [Azure Blob] Removing blob: " + blobName + 
            " from container: " + containerName);
        return blobContainer.remove(blobName) != null;
    }
    
    public Set<String> getAllBlobs(String containerName) {
        System.out.println("  [Azure Blob] Listing all blobs in container: " + containerName);
        return blobContainer.keySet();
    }
}

// Adapter for Azure
class AzureBlobAdapter implements IFileStorage {
    private AzureBlobService azureService;
    private String containerName;
    
    public AzureBlobAdapter(String containerName) {
        this.azureService = new AzureBlobService();
        this.containerName = containerName;
        System.out.println("AzureBlobAdapter initialized for container: " + containerName);
    }
    
    @Override
    public boolean upload(String fileName, byte[] data) {
        return azureService.uploadBlob(containerName, fileName, data);
    }
    
    @Override
    public byte[] download(String fileName) {
        return azureService.downloadBlob(containerName, fileName);
    }
    
    @Override
    public boolean delete(String fileName) {
        return azureService.removeBlob(containerName, fileName);
    }
    
    @Override
    public List<String> listFiles() {
        return new ArrayList<>(azureService.getAllBlobs(containerName));
    }
}

// ============================================================================
// ADAPTEE 3: Google Cloud Storage (Yet another different API)
// ============================================================================
class GoogleCloudStorageService {
    private Map<String, byte[]> gcsObjects = new HashMap<>();
    
    public void create(String bucketId, String objectId, byte[] content) {
        System.out.println("[Google Cloud] Creating object: " + objectId + 
            " in bucket: " + bucketId);
        gcsObjects.put(objectId, content);
    }
    
    public byte[] read(String bucketId, String objectId) {
        System.out.println("[Google Cloud] Reading object: " + objectId + 
            " from bucket: " + bucketId);
        return gcsObjects.get(objectId);
    }
    
    public void destroy(String bucketId, String objectId) {
        System.out.println("[Google Cloud] Destroying object: " + objectId + 
            " from bucket: " + bucketId);
        gcsObjects.remove(objectId);
    }
    
    public List<String> list(String bucketId) {
        System.out.println("[Google Cloud] Listing objects in bucket: " + bucketId);
        return new ArrayList<>(gcsObjects.keySet());
    }
}

// Adapter for Google Cloud
class GoogleCloudAdapter implements IFileStorage {
    private GoogleCloudStorageService gcsService;
    private String bucketId;
    
    public GoogleCloudAdapter(String bucketId) {
        this.gcsService = new GoogleCloudStorageService();
        this.bucketId = bucketId;
        System.out.println("GoogleCloudAdapter initialized for bucket: " + bucketId);
    }
    
    @Override
    public boolean upload(String fileName, byte[] data) {
        try {
            gcsService.create(bucketId, fileName, data);
            return true;
        } catch (Exception e) {
            System.err.println("GCS upload failed: " + e.getMessage());
            return false;
        }
    }
    
    @Override
    public byte[] download(String fileName) {
        return gcsService.read(bucketId, fileName);
    }
    
    @Override
    public boolean delete(String fileName) {
        try {
            gcsService.destroy(bucketId, fileName);
            return true;
        } catch (Exception e) {
            System.err.println("GCS delete failed: " + e.getMessage());
            return false;
        }
    }
    
    @Override
    public List<String> listFiles() {
        return gcsService.list(bucketId);
    }
}

// ============================================================================
// Application - Uses only the IFileStorage interface
// ============================================================================
class FileManager {
    private IFileStorage storage;
    
    public FileManager(IFileStorage storage) {
        this.storage = storage;
    }
    
    public void switchProvider(IFileStorage newStorage) {
        System.out.println("\n Switching storage provider...\n");
        this.storage = newStorage;
    }
    
    public void uploadFile(String fileName, String content) {
        byte[] data = content.getBytes();
        boolean success = storage.upload(fileName, data);
        System.out.println(success ? " Upload successful" : " Upload failed");
    }
    
    public void downloadFile(String fileName) {
        byte[] data = storage.download(fileName);
        if (data != null) {
            System.out.println(" Downloaded: " + new String(data));
        } else {
            System.out.println(" File not found");
        }
    }
    
    public void deleteFile(String fileName) {
        boolean success = storage.delete(fileName);
        System.out.println(success ? " Delete successful" : " Delete failed");
    }
    
    public void listAllFiles() {
        List<String> files = storage.listFiles();
        System.out.println(" Files: " + (files.isEmpty() ? "(empty)" : files));
    }
}

// Demo Application
public class AdapterPattern {
    public static void main(String[] args) {
        System.out.println("  CLOUD STORAGE ADAPTER PATTERN DEMO\n");
        System.out.println("=".repeat(60) + "\n");
        
        // Using AWS S3
        System.out.println(" Testing with AWS S3:");
        System.out.println("-".repeat(60));
        IFileStorage s3Storage = new S3Adapter("my-s3-bucket");
        FileManager manager = new FileManager(s3Storage);
        
        manager.uploadFile("document.txt", "Hello from S3!");
        manager.uploadFile("image.jpg", "Image data...");
        manager.listAllFiles();
        manager.downloadFile("document.txt");
        System.out.println();
        
        // Switching to Azure
        System.out.println("Testing with Azure Blob Storage:");
        System.out.println("-".repeat(60));
        IFileStorage azureStorage = new AzureBlobAdapter("my-azure-container");
        manager.switchProvider(azureStorage);
        
        manager.uploadFile("report.pdf", "Quarterly report data");
        manager.uploadFile("data.csv", "Sales,Revenue\n100,5000");
        manager.listAllFiles();
        manager.downloadFile("report.pdf");
        manager.deleteFile("data.csv");
        manager.listAllFiles();
        System.out.println();
        
        // // Switching to Google Cloud
        // System.out.println(" Testing with Google Cloud Storage:");
        // System.out.println("-".repeat(60));
        // IFileStorage gcsStorage = new GoogleCloudAdapter("my-gcs-bucket");
        // manager.switchProvider(gcsStorage);
        
        // manager.uploadFile("config.json", "{\"app\": \"demo\"}");
        // manager.uploadFile("backup.zip", "Compressed backup data");
        // manager.listAllFiles();
        // manager.downloadFile("config.json");
        // manager.deleteFile("backup.zip");
        // manager.listAllFiles();
        
        System.out.println("\n" + "=".repeat(60));
        System.out.println(" Demo Complete!");
        System.out.println("\n Key Benefits:");
        System.out.println(" Application code doesn't change when switching providers");
        System.out.println(" Each adapter handles provider-specific API differences");
        System.out.println(" Easy to add new cloud providers");
        System.out.println(" No vendor lock-in!");
    }
}