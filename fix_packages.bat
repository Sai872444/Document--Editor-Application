@echo off
echo Fixing package declarations...

REM Fix Main.java
echo package com.documenteditor; > src\main\java\com\documenteditor\Main.java
type src\main\java\com\documenteditor\Main.java.tmp >> src\main\java\com\documenteditor\Main.java

REM Fix Headline.java  
echo package com.documenteditor.model.elements; > src\main\java\com\documenteditor\model\elements\Headline.java
type src\main\java\com\documenteditor\model\elements\Headline.java.tmp >> src\main\java\com\documenteditor\model\elements\Headline.java

REM Fix Image.java
echo package com.documenteditor.model.elements; > src\main\java\com\documenteditor\model\elements\Image.java
type src\main\java\com\documenteditor\model\elements\Image.java.tmp >> src\main\java\com\documenteditor\model\elements\Image.java

REM Fix Paragraph.java
echo package com.documenteditor.model.elements; > src\main\java\com\documenteditor\model\elements\Paragraph.java
type src\main\java\com\documenteditor\model\elements\Paragraph.java.tmp >> src\main\java\com\documenteditor\model\elements\Paragraph.java

echo Package fixes completed!