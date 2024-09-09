csi_test 3 0 1280 720 /data/ 2 20 25 3
3       /dev/video3
0       sel
w       1280
h       720
/data/  path_name
2       mode
2       test_cnt
25      fps
3       input_mode(AHD720/AHD1080/PAL/NTSC) (TP2815混合制式)


#1080P
csi_test 0 0 1920 1080 /data/ 2 2 25


yuv文件可以用RawViewer.exe打开，如果是YUV420M格式，RawViewer只需要配置正确的分辨率（长宽16倍对齐）即可打开。

调试：
1.出现select timeout 表示 sensor无法出图，通常需要检查sensor驱动。
2.出图帧数可以更多，例如200 300。