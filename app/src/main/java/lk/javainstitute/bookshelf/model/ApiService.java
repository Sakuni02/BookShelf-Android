package lk.javainstitute.bookshelf.model;

import okhttp3.MultipartBody;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.Part;
public interface ApiService {
    @Multipart
    @POST("https://672f-112-134-133-66.ngrok-free.app/ImageTest/ImageUploadServlet")  // Change to your servlet URL
    Call<ResponseBody> uploadImage(@Part MultipartBody.Part file);
}
