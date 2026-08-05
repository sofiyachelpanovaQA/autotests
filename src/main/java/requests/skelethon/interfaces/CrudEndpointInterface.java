package requests.skelethon.interfaces;

import io.restassured.response.ValidatableResponse;
import models.BaseModel;

public interface CrudEndpointInterface {
    Object post(BaseModel model);
    Object get();
    Object get(long id, String param);
    Object put(BaseModel model);
    Object delete(long id);
}
