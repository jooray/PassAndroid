## PassAndroid-NU 3.10.0

### New
- **Add a pass from a photo**: "Take a Photo" in the "+ Add pass" menu photographs a paper ticket or another screen. If there is a QR code or a barcode in the picture, the app draws it again, sharp and black on white, in the same place in the photo.
- **Three ways to look at it**: the photo with the redrawn code, the code only, or the untouched photo. A photo without a code is shown as it is.
- **Works for pictures you already have**: codes are also found in images opened from a file or shared from another app, such as screenshots.
- Recognises QR, Aztec, Data Matrix, PDF417, Code 39, Code 128, EAN and ITF. This happens on the phone, without internet access. The app needs no camera permission because your camera app takes the picture.

### Improved
- Photos that the camera saved sideways are shown upright. Very large pictures are stored smaller.

### Good to know
- A code is redrawn only if it reads back with exactly the same content as the original. Otherwise you get just the photo.
- Pictures imported with earlier versions stay as they are. Import them again to have their codes found.
- The download grows from 2.7 to 6.2 MB because of the library that reads the codes (zxing-cpp, open source).
