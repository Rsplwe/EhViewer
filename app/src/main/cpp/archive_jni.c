#include <stdlib.h>

#include <jni.h>

#include "ehviewer.h"

JNIEXPORT jint JNICALL
Java_com_hippo_ehviewer_jni_ArchiveKt_openArchive(JNIEnv *env, jclass thiz, jint fd, jlong size, jboolean sort_entries) {
    EH_UNUSED(env);
    EH_UNUSED(thiz);
    return eh_open_archive(fd, size, sort_entries);
}

JNIEXPORT jobject JNICALL
Java_com_hippo_ehviewer_jni_ArchiveKt_extractToByteBuffer(JNIEnv *env, jclass thiz, jint index) {
    EH_UNUSED(thiz);
    int64_t size;
    void *addr = eh_extract_to_buffer(index, &size);
    return addr ? (*env)->NewDirectByteBuffer(env, addr, size) : NULL;
}

JNIEXPORT void JNICALL
Java_com_hippo_ehviewer_jni_ArchiveKt_closeArchive(JNIEnv *env, jclass thiz) {
    EH_UNUSED(env);
    EH_UNUSED(thiz);
    eh_close_archive();
}

JNIEXPORT jboolean JNICALL
Java_com_hippo_ehviewer_jni_ArchiveKt_needPassword(JNIEnv *env, jclass thiz) {
    EH_UNUSED(env);
    EH_UNUSED(thiz);
    return eh_need_password();
}

JNIEXPORT jboolean JNICALL
Java_com_hippo_ehviewer_jni_ArchiveKt_providePassword(JNIEnv *env, jclass thiz, jstring str) {
    EH_UNUSED(thiz);
    const char *passwd = (*env)->GetStringUTFChars(env, str, NULL);
    jboolean ret = eh_provide_password(passwd);
    (*env)->ReleaseStringUTFChars(env, str, passwd);
    return ret;
}

JNIEXPORT jstring JNICALL
Java_com_hippo_ehviewer_jni_ArchiveKt_getExtension(JNIEnv *env, jclass thiz, jint index) {
    EH_UNUSED(thiz);
    return (*env)->NewStringUTF(env, eh_get_extension(index));
}

JNIEXPORT jboolean JNICALL
Java_com_hippo_ehviewer_jni_ArchiveKt_extractToFd(JNIEnv *env, jclass thiz, jint index, jint fd) {
    EH_UNUSED(env);
    EH_UNUSED(thiz);
    return eh_extract_to_fd(index, fd);
}

JNIEXPORT void JNICALL
Java_com_hippo_ehviewer_jni_ArchiveKt_releaseByteBuffer(JNIEnv *env, jclass thiz, jobject buffer) {
    EH_UNUSED(thiz);
    eh_release_buffer((*env)->GetDirectBufferAddress(env, buffer));
}

JNIEXPORT void JNICALL
Java_com_hippo_ehviewer_jni_ArchiveKt_archiveFdBatch(JNIEnv *env, jclass clazz, jintArray fd_batch, jobjectArray names, jint arc_fd, jint size) {
    EH_UNUSED(clazz);
    const char **cnames = calloc(size, sizeof(char *));
    jint *fds = (*env)->GetIntArrayElements(env, fd_batch, NULL);
    for (int i = 0; i < size; i++) {
        jobject name = (*env)->GetObjectArrayElement(env, names, i);
        cnames[i] = (*env)->GetStringUTFChars(env, name, NULL);
        (*env)->DeleteLocalRef(env, name);
    }
    eh_archive_fd_batch(fds, cnames, arc_fd, size);
    for (int i = 0; i < size; i++) {
        jobject name = (*env)->GetObjectArrayElement(env, names, i);
        (*env)->ReleaseStringUTFChars(env, name, cnames[i]);
        (*env)->DeleteLocalRef(env, name);
    }
    (*env)->ReleaseIntArrayElements(env, fd_batch, fds, JNI_ABORT);
    free(cnames);
}
