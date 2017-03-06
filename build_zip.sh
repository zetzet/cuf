#!/bin/sh
# small script to bundle the stuff for the SF download
#

VERSION=2.0.8
RELEASE=CUF-Java-$VERSION-2017-03-06

rm -rf $RELEASE
rm -f $RELEASE.zip
mkdir $RELEASE

# first copy the read me
cat > $RELEASE/README.txt <<ReadMeText
CUF 2.0.8
=========
This is a medium feature release (for Java only) with the following changes:
o fixed: a lot of minor bugs (MultiSelectionTableModelAdapter firing only once, JMenu insertion with negative index, EDT exception handling, ..)
o improved: implemented generics for request handling (Request, Response), AspectAdapter and MultiSelectionInList
o changed: switch Intellij to .idea format to make sharing the config simpler (only relevant for CUF core development, not relevant for use)
o changed: NewTableSorter.clearSortingState() is now public so we can force a re-sorting when the data changes during a callback
o added: better list/table/etc. handling:
  + the SwingListSelectionState now also supperts a reverse index
  + the SwingTableModelFillState and SwingTreeModelFillState now allow to change the threshold via setCompareContent()
  + listSelection now supports handing over the index (or the reverse index) in the ref2 attribute
  + listFill, tableFill and treeFill now supports handing over the threshold as a integer in the ref2 attribute
  + a new MinMaxState
  + an opaque attribute to switch a component to opaque when it is disabled
  + optional implementation of the TableFilterPlugin, to enable filtering
  + extUpdRef attribute to the XML description of value models to notify another value model via signalExternalUpdate() if our own value changed. Useful to update 'grandparents' about changes in a aspect adapter or simular down the road.
o updated: dependencies (Junit, jdom2)
o improved: better serialize support for MultiSelectionInList 
o improved: better re-use of glasspane
o improved: made constructor of DialogManager public to allow external usage of the dialog manager

This will be most likely the last Java 7 CUF release, with Java 8 we can greatly improve the callback handling by utilizing lambdas/method references.


Usage
=====
Since CUF 2.0.0, CUF is contained in Maven Central, so you can use the simple lines
    <dependency>
        <groupId>net.sf.cuf</groupId>
        <artifactId>cuf-swing</artifactId>
        <version>$VERSION</version>
    </dependency>
in your Maven pom for your CUF Swing Projects and
    <dependency>
        <groupId>net.sf.cuf</groupId>
        <artifactId>cuf-javafx</artifactId>
        <version>$VERSION</version>
    </dependency>
for your CUF JavaFX Projects to get the latest version of CUF.

As an alternative, the $RELEASE.zip file contains most Maven artefacts as
well as some documentation:

cuf-fw-$VERSION.jar                                the CUF framework (both for Swing/JavaFX)
cuf-fw-$VERSION-sources.jar                        the CUF framework sources
cuf-swing-$VERSION.jar                             the CUF Swing support
cuf-swing-$VERSION-sources.jar                     the CUF Swing support sources
cuf-javafx-$VERSION.jar                            the CUF JavaFX support
cuf-javafx-$VERSION-sources.jar                    the CUF JavaFX support sources

csvview.jar                                        the executable Swing CSV sample app
cuf-csvview-$VERSION-sources.jar                   the sources for the Swing CSV sample app
cuf-csvviewfx-$VERSION-app                         the executable JavaFX CSV sample app
cuf-csvviewfx-$VERSION-sources.jar                 the sources for the JavaFX CSV sample app
cuf-swing-examples-$VERSION-sources.jar            the sources of additional CUF Swing examples

cuf-doc                                         some CUF documentation
ReadMeText

# now copy the files
cp cuf-fw/target/cuf-fw-$VERSION.jar $RELEASE
cp cuf-fw/target/cuf-fw-$VERSION-sources.jar $RELEASE
cp cuf-swing/target/cuf-swing-$VERSION.jar $RELEASE
cp cuf-swing/target/cuf-swing-$VERSION-sources.jar $RELEASE
cp cuf-javafx/target/cuf-javafx-$VERSION.jar $RELEASE
cp cuf-javafx/target/cuf-javafx-$VERSION-sources.jar $RELEASE
cp cuf-csvview/target/csvview.jar $RELEASE
cp cuf-csvview/target/cuf-csvview-$VERSION-sources.jar $RELEASE
cp -r cuf-csvviewfx/target/jfx/app $RELEASE/cuf-csvviewfx-$VERSION-app
cp cuf-csvviewfx/target/cuf-csvviewfx-$VERSION-sources.jar $RELEASE
cp cuf-swing-examples/target/cuf-swing-examples-$VERSION-sources.jar $RELEASE
cp -r cuf-doc $RELEASE

# and zip it
zip -r $RELEASE.zip $RELEASE

