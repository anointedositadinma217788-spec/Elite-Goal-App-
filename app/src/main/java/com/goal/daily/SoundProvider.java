package com.goal.daily;
import android.content.*;
import android.content.res.AssetFileDescriptor;
import android.database.Cursor;
import android.net.Uri;
import java.io.FileNotFoundException;
/** Stable read-only URI exposing only the bundled public alert tone. */
public final class SoundProvider extends ContentProvider {
    @Override public boolean onCreate(){return true;}
    private boolean allowed(Uri uri){return "/attention".equals(uri.getPath());}
    @Override public String getType(Uri uri){return allowed(uri)?"audio/wav":null;}
    @Override public AssetFileDescriptor openAssetFile(Uri uri,String mode)throws FileNotFoundException{
        if(!allowed(uri)||!"r".equals(mode))throw new FileNotFoundException("Unknown sound");
        return getContext().getResources().openRawResourceFd(R.raw.attention_tone);
    }
    @Override public Cursor query(Uri uri,String[] p,String s,String[] a,String o){return null;}
    @Override public Uri insert(Uri uri,ContentValues v){throw new UnsupportedOperationException();}
    @Override public int delete(Uri uri,String s,String[] a){throw new UnsupportedOperationException();}
    @Override public int update(Uri uri,ContentValues v,String s,String[] a){throw new UnsupportedOperationException();}
}
